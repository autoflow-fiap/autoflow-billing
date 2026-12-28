package com.autoflowbilling.application.service;

import com.autoflowbilling.domain.billing.ClosureStatus;
import com.autoflowbilling.domain.billing.FinancialState;
import com.autoflowbilling.domain.billing.PaymentStatus;
import com.autoflowbilling.domain.billing.AttemptStatus;
import com.autoflowbilling.domain.orcamento.StatusOrcamento;
import com.autoflowbilling.domain.orcamento.TipoOrcamento;
import com.autoflowbilling.infrastructure.persistence.entity.billing.BillingClosureEntity;
import com.autoflowbilling.infrastructure.persistence.entity.billing.BillingObligationEntity;
import com.autoflowbilling.infrastructure.persistence.entity.integration.BillingOutboxEntity;
import com.autoflowbilling.infrastructure.persistence.entity.orcamento.OrcamentoPersistenceEntity;
import com.autoflowbilling.infrastructure.persistence.repository.BillingClosureRepository;
import com.autoflowbilling.infrastructure.persistence.repository.BillingObligationRepository;
import com.autoflowbilling.infrastructure.persistence.repository.BillingOutboxRepository;
import com.autoflowbilling.infrastructure.persistence.repository.OrcamentoRepository;
import com.autoflowbilling.infrastructure.persistence.repository.OrcamentoSagaRefRepository;
import com.autoflowbilling.infrastructure.persistence.repository.PaymentAttemptRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class BillingClosureService {
    private final BillingClosureRepository closureRepository;
    private final BillingObligationRepository obligationRepository;
    private final BillingOutboxRepository outboxRepository;
    private final OrcamentoRepository orcamentoRepository;
    private final OrcamentoSagaRefRepository sagaRefRepository;
    private final PaymentAttemptRepository attemptRepository;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public BillingClosureService(BillingClosureRepository closureRepository,
                                 BillingObligationRepository obligationRepository,
                                 BillingOutboxRepository outboxRepository,
                                 OrcamentoRepository orcamentoRepository,
                                 OrcamentoSagaRefRepository sagaRefRepository,
                                 PaymentAttemptRepository attemptRepository,
                                 ObjectMapper objectMapper, Clock clock) {
        this.closureRepository = closureRepository;
        this.obligationRepository = obligationRepository;
        this.outboxRepository = outboxRepository;
        this.orcamentoRepository = orcamentoRepository;
        this.sagaRefRepository = sagaRefRepository;
        this.attemptRepository = attemptRepository;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    /** Dados do comando billing.closure.freeze.v1 necessários para arbitrar o fechamento. */
    public record FreezeCommand(String closureId, Long ordemServicoId, String numeroOs, String snapshotHash,
                                Set<String> additionalRequestIds, String sagaId, String correlationId,
                                UUID causadoraId) {}

    /**
     * Arbitra o fechamento com base nas decisões persistidas no próprio Billing. Reenvios do mesmo
     * closureId reavaliam um fechamento adiado; resultados definitivos nunca mudam.
     */
    @Transactional
    public ClosureStatus freeze(FreezeCommand command) {
        var existing = closureRepository.findById(command.closureId());
        if (existing.isPresent() && existing.get().getStatus() != ClosureStatus.DEFERRED) {
            return existing.get().getStatus();
        }

        var orcamentos = orcamentoRepository.findAllByOrdemServicoId(command.ordemServicoId());
        ClosureStatus status;
        String motivo = null;
        if (orcamentos.stream().noneMatch(o -> o.getTipo() == TipoOrcamento.PRINCIPAL
                && o.getStatus() == StatusOrcamento.APROVADO)) {
            status = ClosureStatus.CONFLICTED;
            motivo = "PRINCIPAL_NOT_APPROVED";
        } else if (orcamentos.stream().anyMatch(o -> o.getTipo() == TipoOrcamento.COMPLEMENTAR
                && o.getStatus() == StatusOrcamento.DISPONIVEL)) {
            status = ClosureStatus.DEFERRED;
            motivo = "ADDITIONAL_PENDING";
        } else if (command.additionalRequestIds().stream()
                .anyMatch(id -> sagaRefRepository.findByAdditionalRequestId(id).isEmpty())) {
            status = ClosureStatus.DEFERRED;
            motivo = "ADDITIONAL_IN_TRANSIT";
        } else {
            status = ClosureStatus.CONFIRMED;
        }

        LocalDateTime agora = LocalDateTime.now(clock);
        var closure = existing.orElseGet(() -> BillingClosureEntity.builder()
                .closureId(command.closureId()).ordemServicoId(command.ordemServicoId())
                .criadoEm(agora).build());
        boolean mudou = existing.isEmpty() || closure.getStatus() != status;
        closure.setNumeroOs(command.numeroOs());
        closure.setSnapshotHash(command.snapshotHash());
        closure.setStatus(status);
        closure.setMotivo(motivo);
        if (status != ClosureStatus.DEFERRED) closure.setResolvidoEm(agora);
        closureRepository.save(closure);

        if (status == ClosureStatus.CONFIRMED) {
            BigDecimal valor = orcamentos.stream()
                    .filter(o -> o.getStatus() == StatusOrcamento.APROVADO)
                    .map(OrcamentoPersistenceEntity::getTotalGeral)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            obligationRepository.findByOrdemServicoId(command.ordemServicoId()).orElseGet(() ->
                    obligationRepository.save(BillingObligationEntity.builder()
                            .ordemServicoId(command.ordemServicoId()).closureId(command.closureId())
                            .valor(valor).moeda("BRL").status(PaymentStatus.PENDENTE)
                            .criadoEm(agora).build()));
        }
        if (mudou) {
            enqueue(command, "billing.closure." + status.name().toLowerCase() + ".v1", status, motivo);
        }
        return status;
    }

    public FinancialState financialState(Long ordemServicoId) {
        var obligation = obligationRepository.findByOrdemServicoId(ordemServicoId);
        if (obligation.isEmpty()) return FinancialState.naoCriado();
        var entity = obligation.get();
        PaymentStatus status = entity.getStatus();
        if (status == PaymentStatus.PENDENTE && attemptRepository.findByObligationId(entity.getId()).stream()
                .anyMatch(a -> a.getStatus() == AttemptStatus.DESCONHECIDO
                        || a.getStatus() == AttemptStatus.PENDENTE)) {
            status = PaymentStatus.DESCONHECIDO;
        }
        return new FinancialState(status, entity.getId().toString(), null);
    }

    private void enqueue(FreezeCommand command, String type, ClosureStatus status, String motivo) {
        UUID messageId = UUID.randomUUID();
        var payload = new LinkedHashMap<String, Object>();
        payload.put("closureId", command.closureId());
        payload.put("status", status.name());
        if (motivo != null) payload.put("motivo", motivo);
        var envelope = new LinkedHashMap<String, Object>();
        envelope.put("naturezaMensagem", "fact");
        envelope.put("tipoMensagem", type);
        envelope.put("versaoEsquema", 1);
        envelope.put("mensagemId", messageId.toString());
        envelope.put("servicoOrigem", "billing");
        envelope.put("ordemServicoId", command.ordemServicoId().toString());
        envelope.put("sagaId", command.sagaId());
        envelope.put("correlationId", command.correlationId());
        envelope.put("idCausadora", command.causadoraId() == null ? null : command.causadoraId().toString());
        envelope.put("chaveIdempotencia", command.closureId() + ":" + type);
        envelope.put("payload", payload);
        try {
            outboxRepository.save(BillingOutboxEntity.builder()
                    .mensagemId(messageId).destinoFila("atendimento-events")
                    .tipoMensagem(type).chaveIdempotencia(command.closureId() + ":" + type)
                    .payloadJson(objectMapper.writeValueAsString(envelope))
                    .criadoEm(LocalDateTime.now(clock)).quantidadeTentativas(0).build());
        } catch (Exception exception) {
            throw new IllegalStateException("Não foi possível serializar evento Billing", exception);
        }
    }
}
