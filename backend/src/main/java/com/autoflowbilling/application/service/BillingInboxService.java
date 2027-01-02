package com.autoflowbilling.application.service;

import com.autoflowbilling.domain.orcamento.ClienteOrcamentoSnapshot;
import com.autoflowbilling.domain.orcamento.BillingOrderIdentity;
import com.autoflowbilling.domain.orcamento.Orcamento;
import com.autoflowbilling.domain.orcamento.OrcamentoReferenciaIntegracao;
import com.autoflowbilling.domain.orcamento.OrcamentoServico;
import com.autoflowbilling.domain.orcamento.StatusOrcamento;
import com.autoflowbilling.domain.orcamento.TipoOrcamento;
import com.autoflowbilling.domain.orcamento.VeiculoOrcamentoSnapshot;
import com.autoflowbilling.application.port.out.BillingOrderIdentityPort;
import com.autoflowbilling.application.port.out.QuotePublicationIdempotencyPort;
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
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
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
    private final BillingOrderIdentityPort identityPort;
    private final QuotePublicationIdempotencyPort quoteIdempotencyPort;

    public BillingInboxService(BillingInboxRepository repository, ObjectMapper objectMapper, Clock clock,
                               BillingClosureService closureService,
                               OrcamentoRepository orcamentoRepository,
                               OrcamentoPersistenceMapper orcamentoMapper,
                               OrcamentoSagaRefRepository sagaRefRepository,
                               BillingOutboxRepository outboxRepository,
                               BillingOrderIdentityPort identityPort,
                               QuotePublicationIdempotencyPort quoteIdempotencyPort) {
        this.repository = repository;
        this.objectMapper = objectMapper;
        this.clock = clock;
        this.closureService = closureService;
        this.orcamentoRepository = orcamentoRepository;
        this.orcamentoMapper = orcamentoMapper;
        this.sagaRefRepository = sagaRefRepository;
        this.outboxRepository = outboxRepository;
        this.identityPort = identityPort;
        this.quoteIdempotencyPort = quoteIdempotencyPort;
    }

    /**
     * Processa o comando e registra o Inbox na mesma transação. Qualquer falha propaga e desfaz
     * todos os efeitos; a mensagem permanece na fila e segue para a DLQ após o limite de recebimentos.
     */
    @Transactional
    public boolean process(UUID messageId, String type, String idemKey, String payloadJson) {
        var existing = repository.findById(messageId);
        if (existing.isPresent() && existing.get().getProcessadoEm() != null) {
            if (!payloadJson.equals(existing.get().getPayloadJson())) {
                throw new IllegalArgumentException("Mensagem " + messageId + " reenviada com conteúdo diferente");
            }
            return true;
        }
        JsonNode envelope;
        try {
            envelope = objectMapper.readTree(payloadJson);
        } catch (Exception exception) {
            throw new IllegalArgumentException("Envelope inválido", exception);
        }
        boolean publicacaoCanonica = "billing.quote.publish.v1".equals(type) && envelope.has("idMensagem");
        if (!publicacaoCanonica && supportsIdempotencyKey(type) && idemKey != null && !idemKey.isBlank()) {
            var byKey = repository.findByTipoMensagemAndChaveIdempotencia(type, idemKey);
            if (byKey.isPresent() && byKey.get().getProcessadoEm() != null) {
                if (!payloadJson.equals(byKey.get().getPayloadJson())) {
                    throw new IllegalArgumentException("Chave de idempotência reutilizada com conteúdo diferente");
                }
                return true;
            }
        }
        boolean processed = switch (type) {
            case "billing.quote.publish.v1", "billing.additional-quote.publish.v1" ->
                    processarPublicacao(messageId, type, idemKey, envelope);
            case "billing.closure.freeze.v1" -> {
                processarFechamento(messageId, envelope);
                yield true;
            }
            default -> throw new IllegalArgumentException("Tipo de comando não suportado: " + type);
        };
        if (!processed) return true;
        BillingInboxEntity inbox = existing.orElseGet(() -> BillingInboxEntity.builder()
                .mensagemId(messageId).tipoMensagem(type).chaveIdempotencia(idemKey).build());
        inbox.setPayloadJson(payloadJson);
        inbox.setProcessadoEm(LocalDateTime.now(clock));
        inbox.setUltimoErro(null);
        repository.save(inbox);
        return true;
    }

    private boolean supportsIdempotencyKey(String type) {
        return "billing.quote.publish.v1".equals(type)
                || "billing.additional-quote.publish.v1".equals(type);
    }

    private boolean processarPublicacao(UUID messageId, String type, String idemKey, JsonNode envelope) {
        if (envelope.has("idMensagem")) {
            return processarPublicacaoDeOrcamento(messageId, type, idemKey, envelope);
        }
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
            if (sagaRefRepository.findByAdditionalRequestId(additionalRequestId).isPresent()) return true;
        }
        var ultimo = orcamentoRepository.findTopByOrdemServicoIdAndTipoOrderByVersaoDesc(ordemServicoId, tipo);
        if (!adicional && ultimo.isPresent()) return true;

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
        return true;
    }

    private boolean processarPublicacaoDeOrcamento(UUID messageId, String type, String idemKey, JsonNode envelope) {
        if (!"billing.quote.publish.v1".equals(type)) {
            throw new IllegalArgumentException("A primeira fatia F4 aceita apenas billing.quote.publish.v1");
        }
        if (!"command".equals(requiredText(envelope, "naturezaMensagem"))
                || envelope.path("versaoEsquema").asInt(0) != 1
                || !"atendimento".equals(requiredText(envelope, "servicoOrigem"))
                || !"quote".equals(requiredText(envelope, "tipoAgregado"))) {
            throw new IllegalArgumentException("Envelope incompatível com billing.quote.publish.v1");
        }
        UUID osId = UUID.fromString(requiredText(envelope, "ordemServicoId"));
        UUID filialId = UUID.fromString(requiredText(envelope, "filialId"));
        UUID quoteId = UUID.fromString(requiredText(envelope.path("dados"), "idOrcamento"));
        if (!quoteId.toString().equals(requiredText(envelope, "idAgregado"))) {
            throw new IllegalArgumentException("idAgregado deve corresponder ao idOrcamento publicado");
        }
        UUID.fromString(requiredText(envelope, "idSaga"));
        UUID.fromString(requiredText(envelope, "correlationId"));
        UUID.fromString(requiredText(envelope, "idCausadora"));
        UUID envelopeMessageId = UUID.fromString(requiredText(envelope, "idMensagem"));
        if (!messageId.equals(envelopeMessageId)) {
            throw new IllegalArgumentException("idMensagem diverge do identificador recebido pelo Billing");
        }
        String key = requiredText(envelope, "chaveIdempotencia");
        if (!key.equals(idemKey)) {
            throw new IllegalArgumentException("Chave recebida diverge de chaveIdempotencia no envelope");
        }
        if (key.length() < 16 || key.length() > 128 || envelope.path("versaoAgregado").asInt(0) < 1
                || envelope.path("sequenciaPublicacao").asInt(0) < 1) {
            throw new IllegalArgumentException("Metadados de idempotência/versão inválidos no envelope Billing F4");
        }
        try {
            java.time.Instant.parse(requiredText(envelope, "ocorridoEm"));
        } catch (java.time.format.DateTimeParseException exception) {
            throw new IllegalArgumentException("ocorridoEm inválido no envelope Billing F4", exception);
        }
        JsonNode dados = envelope.path("dados");
        int revision = dados.path("revisaoOrcamento").asInt(0);
        if (revision < 1 || !"MAIN".equals(requiredText(dados, "tipo"))) {
            throw new IllegalArgumentException("Revisão ou tipo do orçamento F4 inválido");
        }
        if (envelope.path("versaoAgregado").asInt(0) != revision) {
            throw new IllegalArgumentException("versaoAgregado diverge de revisaoOrcamento");
        }
        JsonNode source = dados.path("referenciaOrigem");
        if (!"DIAGNOSIS".equals(requiredText(source, "tipo"))) {
            throw new IllegalArgumentException("billing.quote.publish exige origem DIAGNOSIS nesta fatia");
        }
        UUID diagnosisId = UUID.fromString(requiredText(source, "identificador"));
        int diagnosisRevision = source.path("revisao").asInt(0);
        if (diagnosisRevision < 1) throw new IllegalArgumentException("Revisão de diagnóstico inválida");
        var claim = quoteIdempotencyPort.claim(key, fingerprint(envelope));
        if (claim == QuotePublicationIdempotencyPort.ClaimResult.DUPLICATE) return false;
        if (claim == QuotePublicationIdempotencyPort.ClaimResult.CONFLICT) {
            throw new IllegalArgumentException("Chave de idempotência reutilizada com conteúdo diferente");
        }
        var existentQuote = orcamentoRepository.findByIdOrcamento(quoteId);
        if (existentQuote.isPresent()) {
            throw new IllegalArgumentException("idOrcamento já processado fora do retry idempotente da mensagem");
        }
        JsonNode lines = dados.path("linhas");
        if (!lines.isArray() || lines.isEmpty()) throw new IllegalArgumentException("Orçamento sem linhas");
        List<OrcamentoServico> servicos = new ArrayList<>();
        for (JsonNode line : lines) {
            String name = requiredText(line, "descricao");
            BigDecimal quantity = decimal(line.path("quantidade"));
            String unitText = requiredText(line, "valorUnitarioReferencia");
            if (!unitText.matches("\\d+\\.\\d{2}")) {
                throw new IllegalArgumentException("valorUnitarioReferencia deve seguir o formato decimal BRL do contrato");
            }
            BigDecimal unit = new BigDecimal(unitText);
            if (quantity.signum() <= 0 || !"BRL".equals(requiredText(line, "moeda"))) {
                throw new IllegalArgumentException("Linha de orçamento exige quantidade positiva e moeda BRL");
            }
            BigDecimal lineTotal = unit.multiply(quantity).setScale(2, RoundingMode.HALF_UP);
            servicos.add(OrcamentoServico.builder().nome(name).quantidade(quantity)
                    .valorUnitario(unit).moeda("BRL").valor(lineTotal).build());
        }
        BigDecimal total = servicos.stream().map(OrcamentoServico::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, java.math.RoundingMode.HALF_UP);
        BillingOrderIdentity identity = identityPort.getOrCreate(osId, filialId);
        if (!identity.filialId().equals(filialId)) {
            throw new IllegalArgumentException("filialId diverge da identidade local persistida no Billing");
        }
        LocalDateTime agora = LocalDateTime.now(clock);
        var quote = Orcamento.builder()
                .ordemServicoId(identity.id())
                .numeroOs("OS-" + osId)
                .tipo(TipoOrcamento.PRINCIPAL)
                .versao(revision)
                .status(StatusOrcamento.DISPONIVEL)
                .criadoEm(agora).disponibilizadoEm(agora)
                .totalServicos(total).totalItens(BigDecimal.ZERO).totalGeral(total)
                .servicos(servicos).itens(List.of()).moeda("BRL")
                .referenciaIntegracao(new OrcamentoReferenciaIntegracao(osId, filialId, quoteId,
                        "DIAGNOSIS", diagnosisId, diagnosisRevision))
                .cliente(ClienteOrcamentoSnapshot.builder().nome("Cliente F4").cpfCnpj("").email("").build())
                .veiculo(VeiculoOrcamentoSnapshot.builder().placa("").build()).build();
        var entity = orcamentoMapper.toEntity(quote);
        entity.setOsId(osId);
        entity.setIdOrcamento(quoteId);
        orcamentoRepository.save(entity);
        String sagaId = requiredText(envelope, "idSaga");
        String correlationId = requiredText(envelope, "correlationId");
        sagaRefRepository.save(OrcamentoSagaRefEntity.builder().orcamentoId(entity.getId())
                .sagaId(sagaId).correlationId(correlationId).build());

        UUID eventId = UUID.randomUUID();
        Map<String, Object> eventData = Map.of("idOrcamento", quoteId.toString(), "revisaoOrcamento", revision,
                "tipo", "MAIN", "total", total.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString(),
                "moeda", "BRL", "disponivelEm", agora.atOffset(java.time.ZoneOffset.UTC).toString());
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("naturezaMensagem", "event");
        event.put("tipoMensagem", "billing.quote.available.v1");
        event.put("versaoEsquema", 1);
        event.put("idMensagem", eventId.toString());
        event.put("servicoOrigem", "billing");
        event.put("ordemServicoId", osId.toString());
        event.put("filialId", filialId.toString());
        event.put("correlationId", correlationId);
        event.put("idCausadora", messageId.toString());
        event.put("idSaga", sagaId);
        event.put("chaveIdempotencia", "quote-available:" + quoteId + ":" + revision);
        event.put("tipoAgregado", "quote");
        event.put("idAgregado", quoteId.toString());
        event.put("versaoAgregado", revision);
        event.put("sequenciaPublicacao", 1);
        event.put("ocorridoEm", agora.atOffset(java.time.ZoneOffset.UTC).toString());
        event.put("dados", eventData);
        try {
            outboxRepository.save(BillingOutboxEntity.builder().mensagemId(eventId)
                    .destinoFila("atendimento-events").tipoMensagem("billing.quote.available.v1")
                    .chaveIdempotencia("quote-available:" + quoteId + ":" + revision)
                    .payloadJson(objectMapper.writeValueAsString(event)).criadoEm(agora)
                    .quantidadeTentativas(0).build());
        } catch (Exception exception) {
            throw new IllegalStateException("Não foi possível gravar o evento F4 do orçamento", exception);
        }
        return true;
    }

    private String fingerprint(JsonNode envelope) {
        try {
            ObjectNode canonicalEnvelope = (ObjectNode) canonicalize(envelope, true);
            byte[] canonicalPayload = objectMapper.writeValueAsBytes(canonicalEnvelope);
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(canonicalPayload);
            return java.util.HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException | com.fasterxml.jackson.core.JsonProcessingException exception) {
            throw new IllegalStateException("Não foi possível calcular a impressão digital do comando", exception);
        }
    }

    private JsonNode canonicalize(JsonNode node, boolean topLevel) {
        if (node.isObject()) {
            ObjectNode canonical = objectMapper.createObjectNode();
            TreeMap<String, JsonNode> sortedFields = new TreeMap<>();
            node.fields().forEachRemaining(entry -> {
                if (!topLevel || !"idMensagem".equals(entry.getKey())) {
                    sortedFields.put(entry.getKey(), entry.getValue());
                }
            });
            sortedFields.forEach((name, value) -> canonical.set(name, canonicalize(value, false)));
            return canonical;
        }
        if (node.isArray()) {
            ArrayNode canonical = objectMapper.createArrayNode();
            node.forEach(value -> canonical.add(canonicalize(value, false)));
            return canonical;
        }
        return node.deepCopy();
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

    private static String requiredText(JsonNode node, String field) {
        String value = node.path(field).asText("");
        if (value.isBlank()) throw new IllegalArgumentException("Campo obrigatório ausente: " + field);
        return value;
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
