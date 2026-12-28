package com.autoflowbilling.application.service;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.input.orcamento.OrcamentoFiltro;
import com.autoflowbilling.domain.orcamento.Orcamento;
import com.autoflowbilling.domain.orcamento.StatusOrcamento;
import com.autoflowbilling.infrastructure.persistence.mapper.OrcamentoPersistenceMapper;
import com.autoflowbilling.infrastructure.persistence.repository.OrcamentoRepository;
import com.autoflowbilling.infrastructure.persistence.repository.OrcamentoSagaRefRepository;
import com.autoflowbilling.infrastructure.persistence.repository.OrcamentoSpecifications;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import com.autoflowbilling.infrastructure.persistence.repository.BillingOutboxRepository;
import com.autoflowbilling.infrastructure.persistence.entity.integration.BillingOutboxEntity;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class OrcamentoService {
    private final OrcamentoRepository repository;
    private final OrcamentoPersistenceMapper mapper;
    private final Clock clock;
    private final BillingOutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;
    private final OrcamentoSagaRefRepository sagaRefRepository;

    public OrcamentoService(OrcamentoRepository repository, OrcamentoPersistenceMapper mapper, Clock clock,
                            BillingOutboxRepository outboxRepository, ObjectMapper objectMapper,
                            OrcamentoSagaRefRepository sagaRefRepository) {
        this.sagaRefRepository = sagaRefRepository;
        this.repository = repository;
        this.mapper = mapper;
        this.clock = clock;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    public List<Orcamento> listar(OrcamentoFiltro filtro) {
        return repository.findAll(OrcamentoSpecifications.comFiltros(filtro)).stream()
                .map(mapper::toDomain).toList();
    }

    public Orcamento buscar(Long id) {
        return repository.findById(id).map(mapper::toDomain)
                .orElseThrow(() -> ApplicationException.notFound("Orçamento não encontrado"));
    }

    @Transactional
    public Orcamento aprovar(Long id, String assinatura, String idempotencyKey) {
        var entity = repository.findByIdForUpdate(id)
                .orElseThrow(() -> ApplicationException.notFound("Orçamento não encontrado"));
        var orcamento = mapper.toDomain(entity);
        if (orcamento.getStatus() == StatusOrcamento.APROVADO) {
            return orcamento;
        }
        if (orcamento.getStatus() != StatusOrcamento.DISPONIVEL) {
            throw ApplicationException.badRequest("Orçamento não está disponível");
        }
        orcamento.aprovar(normalizarAssinatura(assinatura), LocalDateTime.now(clock));
        var saved = mapper.toDomain(repository.save(mapper.toEntity(orcamento)));
        enqueueDecisao(saved, "APPROVE", idempotencyKey);
        return saved;
    }

    @Transactional
    public Orcamento recusar(Long id, String motivo, String assinatura, String idempotencyKey) {
        var entity = repository.findByIdForUpdate(id)
                .orElseThrow(() -> ApplicationException.notFound("Orçamento não encontrado"));
        var orcamento = mapper.toDomain(entity);
        if (orcamento.getStatus() == StatusOrcamento.REPROVADO) {
            return orcamento;
        }
        if (orcamento.getStatus() != StatusOrcamento.DISPONIVEL) {
            throw ApplicationException.badRequest("Orçamento não está disponível");
        }
        if (motivo != null && motivo.trim().length() > 500) {
            throw ApplicationException.badRequest("Motivo da recusa deve ter no máximo 500 caracteres");
        }
        orcamento.recusar(motivo == null ? null : motivo.trim(), normalizarAssinatura(assinatura),
                LocalDateTime.now(clock));
        var saved = mapper.toDomain(repository.save(mapper.toEntity(orcamento)));
        enqueueDecisao(saved, "REJECT", idempotencyKey);
        return saved;
    }

    public Orcamento buscarPorToken(Long id, String token) {
        var orcamento = buscar(id);
        if (token == null || orcamento.getPublicTokenHash() == null
                || orcamento.getPublicTokenExpiraEm() == null
                || orcamento.getPublicTokenExpiraEm().isBefore(LocalDateTime.now(clock))
                || !MessageDigest.isEqual(orcamento.getPublicTokenHash().getBytes(StandardCharsets.UTF_8),
                sha256(token).getBytes(StandardCharsets.UTF_8))) {
            throw ApplicationException.unauthorized("Token inválido ou expirado");
        }
        return orcamento;
    }

    private void enqueueDecisao(Orcamento orcamento, String decisao, String idempotencyKey) {
        String stableKey = (idempotencyKey == null || idempotencyKey.isBlank())
                ? "decision:" + orcamento.getId() + ":" + orcamento.getVersao()
                : idempotencyKey;
        UUID messageId = UUID.randomUUID();
        Map<String, Object> envelope = new LinkedHashMap<>();
        envelope.put("naturezaMensagem", "fact");
        envelope.put("tipoMensagem", orcamento.getTipo() == com.autoflowbilling.domain.orcamento.TipoOrcamento.PRINCIPAL
                ? "billing.quote.decision-recorded.v1"
                : "billing.additional-quote.decision-recorded.v1");
        envelope.put("versaoEsquema", 1);
        envelope.put("mensagemId", messageId.toString());
        envelope.put("servicoOrigem", "billing");
        envelope.put("ordemServicoId", orcamento.getOrdemServicoId().toString());
        var ref = sagaRefRepository.findById(orcamento.getId());
        envelope.put("sagaId", ref.map(r -> r.getSagaId()).orElse(null));
        envelope.put("correlationId", ref.map(r -> r.getCorrelationId()).orElse(null));
        envelope.put("idCausadora", messageId.toString());
        envelope.put("chaveIdempotencia", stableKey);
        envelope.put("payload", Map.of(
                "orcamentoId", orcamento.getId(),
                "versao", orcamento.getVersao(),
                "decisao", decisao,
                "tipoOrcamento", orcamento.getTipo().name()));
        try {
            outboxRepository.save(BillingOutboxEntity.builder()
                    .mensagemId(messageId)
                    .destinoFila("atendimento-events")
                    .tipoMensagem(envelope.get("tipoMensagem").toString())
                    .chaveIdempotencia(stableKey)
                    .payloadJson(objectMapper.writeValueAsString(envelope))
                    .criadoEm(LocalDateTime.now(clock))
                    .quantidadeTentativas(0)
                    .build());
        } catch (Exception exception) {
            throw new IllegalStateException("Não foi possível criar o fato da decisão", exception);
        }
    }

    private String normalizarAssinatura(String assinatura) {
        if (assinatura == null || assinatura.isBlank()) return null;
        String value = assinatura.trim();
        if (value.length() > 120) {
            throw ApplicationException.badRequest("Nome da assinatura deve ter no máximo 120 caracteres");
        }
        return value;
    }

    private static String sha256(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException("Erro ao validar token público", exception);
        }
    }
}
