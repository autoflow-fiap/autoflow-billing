package com.autoflowbilling.application.service;

import com.autoflowbilling.domain.orcamento.ClienteOrcamentoSnapshot;
import com.autoflowbilling.domain.orcamento.Orcamento;
import com.autoflowbilling.domain.orcamento.OrcamentoServico;
import com.autoflowbilling.domain.orcamento.StatusOrcamento;
import com.autoflowbilling.domain.orcamento.TipoOrcamento;
import com.autoflowbilling.domain.orcamento.VeiculoOrcamentoSnapshot;
import com.autoflowbilling.infrastructure.persistence.entity.integration.BillingInboxEntity;
import com.autoflowbilling.infrastructure.persistence.entity.integration.BillingOutboxEntity;
import com.autoflowbilling.infrastructure.persistence.entity.orcamento.OrcamentoSagaRefEntity;
import com.autoflowbilling.infrastructure.persistence.mapper.OrcamentoPersistenceMapper;
import com.autoflowbilling.infrastructure.persistence.repository.BillingInboxRepository;
import com.autoflowbilling.infrastructure.persistence.repository.BillingOutboxRepository;
import com.autoflowbilling.infrastructure.persistence.repository.OrcamentoRepository;
import com.autoflowbilling.infrastructure.persistence.repository.OrcamentoSagaRefRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class BillingInboxService {
    private final BillingInboxRepository repository;
    private final ObjectMapper objectMapper;
    private final Clock clock;
    private final BillingClosureService closureService;
    private final OrcamentoRepository orcamentoRepository;
    private final OrcamentoPersistenceMapper orcamentoMapper;
    private final OrcamentoSagaRefRepository sagaRefRepository;
    private final BillingOutboxRepository outboxRepository;

    public BillingInboxService(BillingInboxRepository repository, ObjectMapper objectMapper, Clock clock,
                               BillingClosureService closureService,
                               OrcamentoRepository orcamentoRepository,
                               OrcamentoPersistenceMapper orcamentoMapper,
                               OrcamentoSagaRefRepository sagaRefRepository,
                               BillingOutboxRepository outboxRepository) {
        this.repository = repository;
        this.objectMapper = objectMapper;
        this.clock = clock;
        this.closureService = closureService;
        this.orcamentoRepository = orcamentoRepository;
        this.orcamentoMapper = orcamentoMapper;
        this.sagaRefRepository = sagaRefRepository;
        this.outboxRepository = outboxRepository;
    }

    /**
     * Processa o comando e registra o Inbox na mesma transação. Qualquer falha propaga e desfaz
     * todos os efeitos; a mensagem permanece na fila e segue para a DLQ após o limite de recebimentos.
     */
    @Transactional
    public boolean process(UUID messageId, String type, String idemKey, String payloadJson) {
        var existing = repository.findById(messageId);
        if (existing.isPresent() && existing.get().getProcessadoEm() != null) {
            return true;
        }
        JsonNode envelope;
        try {
            envelope = objectMapper.readTree(payloadJson);
        } catch (Exception exception) {
            throw new IllegalArgumentException("Envelope inválido", exception);
        }
        switch (type) {
            case "billing.quote.publish.v1", "billing.additional-quote.publish.v1" ->
                    processarPublicacao(messageId, type, envelope);
            case "billing.closure.freeze.v1" -> processarFechamento(messageId, envelope);
            default -> throw new IllegalArgumentException("Tipo de comando não suportado: " + type);
        }
        BillingInboxEntity inbox = existing.orElseGet(() -> BillingInboxEntity.builder()
                .mensagemId(messageId).tipoMensagem(type).chaveIdempotencia(idemKey).build());
        inbox.setPayloadJson(payloadJson);
        inbox.setProcessadoEm(LocalDateTime.now(clock));
        inbox.setUltimoErro(null);
        repository.save(inbox);
        return true;
    }

    private void processarPublicacao(UUID messageId, String type, JsonNode envelope) {
        JsonNode payload = envelope.path("payload");
        long ordemServicoId = ordemServicoId(envelope);
        boolean adicional = "billing.additional-quote.publish.v1".equals(type);
        TipoOrcamento tipo = adicional ? TipoOrcamento.COMPLEMENTAR : TipoOrcamento.PRINCIPAL;
        String additionalRequestId = null;
        if (adicional) {
            additionalRequestId = payload.path("additionalRequestId").asText("");
            if (additionalRequestId.isBlank()) {
                throw new IllegalArgumentException("additionalRequestId obrigatório");
            }
            if (sagaRefRepository.findByAdditionalRequestId(additionalRequestId).isPresent()) return;
        }
        var ultimo = orcamentoRepository.findTopByOrdemServicoIdAndTipoOrderByVersaoDesc(ordemServicoId, tipo);
        if (!adicional && ultimo.isPresent()) return;

        JsonNode cliente = payload.path("cliente");
        JsonNode veiculo = payload.path("veiculo");
        var clienteSnapshot = ClienteOrcamentoSnapshot.builder()
                .nome(valor(cliente, "nome", "Cliente"))
                .cpfCnpj(valor(cliente, "cpfCnpj", ""))
                .email(valor(cliente, "email", ""))
                .telefone(valor(cliente, "telefone", null))
                .build();
        var veiculoSnapshot = VeiculoOrcamentoSnapshot.builder()
                .placa(valor(veiculo, "placa", ""))
                .marca(valor(veiculo, "marca", null))
                .modelo(valor(veiculo, "modelo", null))
                .ano(veiculo.path("ano").isInt() ? veiculo.path("ano").intValue() : null)
                .build();

        List<OrcamentoServico> servicos = extrairServicos(payload);
        BigDecimal total = servicos.stream().map(OrcamentoServico::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        LocalDateTime agora = LocalDateTime.now(clock);
        var orcamento = Orcamento.builder()
                .ordemServicoId(ordemServicoId)
                .numeroOs(payload.path("numeroOs").isTextual()
                        ? payload.path("numeroOs").asText() : "OS-" + ordemServicoId)
                .tipo(tipo).versao(ultimo.map(o -> o.getVersao() + 1).orElse(1))
                .status(StatusOrcamento.DISPONIVEL)
                .criadoEm(agora).disponibilizadoEm(agora)
                .totalServicos(total).totalItens(BigDecimal.ZERO).totalGeral(total)
                .servicos(servicos).itens(List.of())
                .cliente(clienteSnapshot).veiculo(veiculoSnapshot).build();

        var saved = orcamentoRepository.save(orcamentoMapper.toEntity(orcamento));
        String sagaId = texto(envelope, "sagaId");
        String correlationId = texto(envelope, "correlationId");
        sagaRefRepository.save(OrcamentoSagaRefEntity.builder().orcamentoId(saved.getId())
                .sagaId(sagaId).correlationId(correlationId).additionalRequestId(additionalRequestId).build());

        UUID factId = UUID.randomUUID();
        String factType = adicional ? "billing.additional-quote.available.v1" : "billing.quote.available.v1";
        String chave = "quote:" + saved.getId() + ":" + saved.getVersao();
        Map<String, Object> fact = new LinkedHashMap<>();
        fact.put("naturezaMensagem", "fact");
        fact.put("tipoMensagem", factType);
        fact.put("versaoEsquema", 1);
        fact.put("mensagemId", factId.toString());
        fact.put("servicoOrigem", "billing");
        fact.put("ordemServicoId", Long.toString(ordemServicoId));
        fact.put("sagaId", sagaId);
        fact.put("correlationId", correlationId);
        fact.put("idCausadora", messageId.toString());
        fact.put("chaveIdempotencia", chave);
        Map<String, Object> factPayload = new LinkedHashMap<>();
        factPayload.put("orcamentoId", saved.getId());
        factPayload.put("versao", saved.getVersao());
        factPayload.put("tipoOrcamento", tipo.name());
        if (additionalRequestId != null) factPayload.put("additionalRequestId", additionalRequestId);
        fact.put("payload", factPayload);
        try {
            outboxRepository.save(BillingOutboxEntity.builder()
                    .mensagemId(factId).destinoFila("atendimento-events").tipoMensagem(factType)
                    .chaveIdempotencia(chave).payloadJson(objectMapper.writeValueAsString(fact))
                    .criadoEm(agora).quantidadeTentativas(0).build());
        } catch (Exception exception) {
            throw new IllegalStateException("Não foi possível criar o fato de orçamento", exception);
        }
    }

    private void processarFechamento(UUID messageId, JsonNode envelope) {
        JsonNode payload = envelope.path("payload");
        long ordemServicoId = ordemServicoId(envelope);
        String closureId = payload.path("closureId").asText("");
        if (closureId.isBlank()) {
            throw new IllegalArgumentException("closureId obrigatório");
        }
        Set<String> adicionais = new LinkedHashSet<>();
        JsonNode lista = payload.path("adicionais");
        if (lista.isArray()) {
            for (JsonNode item : lista) {
                String id = item.path("additionalRequestId").asText("");
                if (!id.isBlank()) adicionais.add(id);
            }
        }
        closureService.freeze(new BillingClosureService.FreezeCommand(closureId, ordemServicoId,
                payload.path("numeroOs").asText("OS-" + ordemServicoId),
                Integer.toUnsignedString(payload.toString().hashCode()), adicionais,
                texto(envelope, "sagaId"), texto(envelope, "correlationId"), messageId));
    }

    /** Linhas de trabalho propostas (diagnóstico ou adicional); o valor é preço de referência x quantidade. */
    private List<OrcamentoServico> extrairServicos(JsonNode payload) {
        JsonNode origem = payload.has("proposta") ? payload.path("proposta") : payload.path("diagnostico");
        JsonNode linhas = origem.path("trabalhoProposto");
        if (!linhas.isArray()) linhas = origem.path("linhas");
        List<OrcamentoServico> servicos = new ArrayList<>();
        if (linhas.isArray()) {
            for (JsonNode linha : linhas) {
                String nome = firstText(linha, "descricaoCongelada", "descricao", "nome");
                int quantidade = Math.max(1, linha.path("quantidade").asInt(1));
                BigDecimal unitario = decimal(linha.path("valorUnitarioReferencia"));
                servicos.add(OrcamentoServico.builder()
                        .nome(nome == null ? "Serviço" : nome)
                        .valor(unitario.multiply(BigDecimal.valueOf(quantidade))).build());
            }
        }
        JsonNode ids = payload.path("servicoIds");
        if (servicos.isEmpty() && ids.isArray()) {
            for (JsonNode id : ids) {
                servicos.add(OrcamentoServico.builder().servicoId(id.asLong())
                        .nome("Serviço " + id.asText()).valor(BigDecimal.ZERO).build());
            }
        }
        return servicos;
    }

    private static BigDecimal decimal(JsonNode node) {
        if (node.isNumber()) return node.decimalValue();
        try {
            return node.isTextual() ? new BigDecimal(node.asText()) : BigDecimal.ZERO;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Valor monetário inválido: " + node.asText(), exception);
        }
    }

    private static String firstText(JsonNode node, String... fields) {
        for (String field : fields) {
            String value = node.path(field).asText("");
            if (!value.isBlank()) return value;
        }
        return null;
    }

    private static long ordemServicoId(JsonNode envelope) {
        long id = envelope.path("ordemServicoId").asLong(envelope.path("payload").path("ordemServicoId").asLong(0));
        if (id <= 0) throw new IllegalArgumentException("ordemServicoId obrigatório");
        return id;
    }

    private static String valor(JsonNode node, String field, String fallback) {
        String value = node.path(field).asText("");
        return value.isBlank() ? fallback : value;
    }

    private static String texto(JsonNode envelope, String field) {
        String value = envelope.path(field).asText("");
        return value.isBlank() ? null : value;
    }
}
