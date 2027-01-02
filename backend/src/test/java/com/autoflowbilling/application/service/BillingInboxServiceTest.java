package com.autoflowbilling.application.service;

import com.autoflowbilling.infrastructure.persistence.entity.integration.BillingInboxEntity;
import com.autoflowbilling.infrastructure.persistence.entity.integration.BillingOutboxEntity;
import com.autoflowbilling.infrastructure.persistence.entity.orcamento.OrcamentoPersistenceEntity;
import com.autoflowbilling.infrastructure.persistence.entity.orcamento.OrcamentoSagaRefEntity;
import com.autoflowbilling.infrastructure.persistence.mapper.OrcamentoPersistenceMapper;
import com.autoflowbilling.infrastructure.persistence.repository.*;
import com.autoflowbilling.application.port.out.BillingOrderIdentityPort;
import com.autoflowbilling.application.port.out.QuotePublicationIdempotencyPort;
import com.autoflowbilling.domain.orcamento.BillingOrderIdentity;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BillingInboxServiceTest {
    private BillingInboxRepository inbox;
    private OrcamentoRepository orcamentos;
    private OrcamentoSagaRefRepository sagaRefs;
    private BillingOutboxRepository outbox;
    private BillingOrderIdentityPort identities;
    private QuotePublicationIdempotencyPort quoteIdempotency;
    private BillingClosureService closureService;
    private BillingInboxService service;

    @BeforeEach
    void setUp() {
        inbox = mock(BillingInboxRepository.class);
        orcamentos = mock(OrcamentoRepository.class);
        sagaRefs = mock(OrcamentoSagaRefRepository.class);
        outbox = mock(BillingOutboxRepository.class);
        identities = mock(BillingOrderIdentityPort.class);
        quoteIdempotency = mock(QuotePublicationIdempotencyPort.class);
        closureService = mock(BillingClosureService.class);
        service = new BillingInboxService(inbox, new ObjectMapper(),
                Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC),
                closureService, orcamentos, new OrcamentoPersistenceMapper(),
                sagaRefs, outbox, identities, quoteIdempotency);
        when(quoteIdempotency.claim(any(), anyString()))
                .thenReturn(QuotePublicationIdempotencyPort.ClaimResult.CLAIMED);
        when(orcamentos.save(any())).thenAnswer(call -> {
            OrcamentoPersistenceEntity entity = call.getArgument(0);
            entity.setId(77L);
            return entity;
        });
    }

    private static String publish(String type, String payload) {
        return """
                {"tipoMensagem":"%s","ordemServicoId":"10","sagaId":"saga-1","correlationId":"corr-1",
                 "payload":%s}""".formatted(type, payload);
    }

    @Test
    void publishesQuoteWithPricesAndAvailableFactCarryingSaga() throws Exception {
        var messageId = UUID.randomUUID();
        String json = publish("billing.quote.publish.v1", """
                {"numeroOs":"OS-10","cliente":{"nome":"Ana"},"veiculo":{"placa":"ABC1D23"},
                 "diagnostico":{"trabalhoProposto":[
                   {"descricaoCongelada":"Ignição","quantidade":2,"valorUnitarioReferencia":"428.00"}]}}""");

        assertTrue(service.process(messageId, "billing.quote.publish.v1", "orcamento-principal-10", json));

        var saved = ArgumentCaptor.forClass(OrcamentoPersistenceEntity.class);
        verify(orcamentos).save(saved.capture());
        assertEquals(0, new java.math.BigDecimal("856.00").compareTo(saved.getValue().getTotalGeral()));
        var fact = ArgumentCaptor.forClass(BillingOutboxEntity.class);
        verify(outbox).save(fact.capture());
        var node = new ObjectMapper().readTree(fact.getValue().getPayloadJson());
        assertEquals("billing.quote.available.v1", node.path("tipoMensagem").asText());
        assertEquals("saga-1", node.path("sagaId").asText());
        assertEquals("10", node.path("ordemServicoId").asText());
        verify(inbox).save(any(BillingInboxEntity.class));
    }

    @Test
    void duplicateMessageIsAcknowledgedWithoutReprocessing() {
        var messageId = UUID.randomUUID();
        when(inbox.findById(messageId)).thenReturn(Optional.of(BillingInboxEntity.builder()
                .mensagemId(messageId).payloadJson("{}").processadoEm(java.time.LocalDateTime.now()).build()));

        assertTrue(service.process(messageId, "billing.quote.publish.v1", "k", "{}"));

        verifyNoInteractions(orcamentos, outbox);
    }

    @Test
    void idempotencyKeyRequiresTheSameCommandBodyAcrossMessageIds() {
        var firstMessageId = UUID.randomUUID();
        String type = "billing.quote.publish.v1";
        String body = publish(type, "{\"numeroOs\":\"OS-10\",\"cliente\":{},\"veiculo\":{}}");
        assertTrue(service.process(firstMessageId, type, "stable-key", body));

        var saved = ArgumentCaptor.forClass(BillingInboxEntity.class);
        verify(inbox).save(saved.capture());
        when(inbox.findByTipoMensagemAndChaveIdempotencia(type, "stable-key"))
                .thenReturn(Optional.of(saved.getValue()));

        assertTrue(service.process(UUID.randomUUID(), type, "stable-key", body));
        String changedBody = body.replace("OS-10", "OS-11");
        assertThrows(IllegalArgumentException.class,
                () -> service.process(UUID.randomUUID(), type, "stable-key", changedBody));

        verify(orcamentos, times(1)).save(any());
        verify(inbox, times(1)).save(any());
    }

    @Test
    void closureWithSameIdempotencyKeyIsReevaluatedForEachDelivery() {
        String type = "billing.closure.freeze.v1";
        String body = publish(type, "{\"closureId\":\"closure-10\",\"numeroOs\":\"OS-10\"}");

        assertTrue(service.process(UUID.randomUUID(), type, "closure-key-123456", body));
        assertTrue(service.process(UUID.randomUUID(), type, "closure-key-123456", body));

        verify(closureService, times(2)).freeze(any(BillingClosureService.FreezeCommand.class));
        verify(inbox, times(2)).save(any(BillingInboxEntity.class));
    }

    @Test
    void publicacaoDeOrcamentoPersisteNoBillingEPublicaEventoDisponivel() throws Exception {
        UUID osId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        UUID quoteId = UUID.randomUUID();
        UUID messageId = UUID.randomUUID();
        when(identities.getOrCreate(osId, branchId))
                .thenReturn(new BillingOrderIdentity(91L, osId, branchId));

        assertTrue(service.process(messageId, "billing.quote.publish.v1", "quote-publish-key-1234",
                orcamentoPublicado(messageId, osId, branchId, quoteId)));

        var quote = ArgumentCaptor.forClass(OrcamentoPersistenceEntity.class);
        verify(orcamentos).save(quote.capture());
        assertEquals(osId, quote.getValue().getOsId());
        assertEquals(quoteId, quote.getValue().getIdOrcamento());
        assertEquals(branchId, quote.getValue().getFilialId());
        assertEquals("DIAGNOSIS", quote.getValue().getReferenciaOrigemTipo());
        assertNotNull(quote.getValue().getReferenciaOrigemId());
        assertEquals(1, quote.getValue().getReferenciaOrigemRevisao());
        assertEquals("BRL", quote.getValue().getMoeda());
        assertEquals(new java.math.BigDecimal("1"), quote.getValue().getServicos().getFirst().getQuantidade());
        assertEquals(new java.math.BigDecimal("428.00"), quote.getValue().getServicos().getFirst().getValorUnitario());
        assertEquals("BRL", quote.getValue().getServicos().getFirst().getMoeda());
        assertEquals(new java.math.BigDecimal("428.00"), quote.getValue().getServicos().getFirst().getValor());
        assertEquals(0, new java.math.BigDecimal("428.00").compareTo(quote.getValue().getTotalGeral()));
        var fact = ArgumentCaptor.forClass(BillingOutboxEntity.class);
        verify(outbox).save(fact.capture());
        assertEquals("billing.quote.available.v1", new ObjectMapper().readTree(fact.getValue().getPayloadJson())
                .path("tipoMensagem").asText());
        verify(identities).getOrCreate(osId, branchId);
        verify(inbox).save(any());
    }

    @Test
    void republicacaoComMesmaChaveEConteudoEReconhecida() throws Exception {
        UUID osId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        UUID quoteId = UUID.randomUUID();
        UUID firstMessageId = UUID.randomUUID();
        UUID secondMessageId = UUID.randomUUID();
        when(identities.getOrCreate(osId, branchId))
                .thenReturn(new BillingOrderIdentity(91L, osId, branchId));

        Map<String, Object> envelope = envelopePublicacaoOrcamento(firstMessageId, osId, branchId, quoteId);
        ObjectMapper mapper = new ObjectMapper();
        String firstBody = mapper.writeValueAsString(envelope);
        envelope.put("idMensagem", secondMessageId.toString());
        String retryBody = mapper.writeValueAsString(envelope);

        when(quoteIdempotency.claim(eq("quote-publish-key-1234"), anyString()))
                .thenReturn(QuotePublicationIdempotencyPort.ClaimResult.CLAIMED,
                        QuotePublicationIdempotencyPort.ClaimResult.DUPLICATE);

        assertTrue(service.process(firstMessageId, "billing.quote.publish.v1", "quote-publish-key-1234", firstBody));
        assertTrue(service.process(secondMessageId, "billing.quote.publish.v1", "quote-publish-key-1234", retryBody));

        verify(orcamentos, times(1)).save(any());
        verify(outbox, times(1)).save(any());
        verify(inbox, times(1)).save(any());
    }

    @Test
    void reusoDeChaveComConteudoDiferenteEntraEmConflito() throws Exception {
        UUID osId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        UUID quoteId = UUID.randomUUID();
        UUID firstMessageId = UUID.randomUUID();
        UUID conflictingMessageId = UUID.randomUUID();
        when(identities.getOrCreate(osId, branchId))
                .thenReturn(new BillingOrderIdentity(91L, osId, branchId));

        Map<String, Object> firstEnvelope = envelopePublicacaoOrcamento(firstMessageId, osId, branchId, quoteId);
        Map<String, Object> conflictingEnvelope = envelopePublicacaoOrcamento(conflictingMessageId, osId, branchId, quoteId);
        Map<String, Object> conflictingData = (Map<String, Object>) conflictingEnvelope.get("dados");
        Map<String, Object> conflictingLine = new java.util.LinkedHashMap<>(
                (Map<String, Object>) ((List<?>) conflictingData.get("linhas")).getFirst());
        conflictingLine.put("valorUnitarioReferencia", "999.00");
        conflictingData.put("linhas", List.of(conflictingLine));
        when(quoteIdempotency.claim(eq("quote-publish-key-1234"), anyString()))
                .thenReturn(QuotePublicationIdempotencyPort.ClaimResult.CLAIMED,
                        QuotePublicationIdempotencyPort.ClaimResult.CONFLICT);

        ObjectMapper mapper = new ObjectMapper();
        assertTrue(service.process(firstMessageId, "billing.quote.publish.v1", "quote-publish-key-1234",
                mapper.writeValueAsString(firstEnvelope)));
        assertThrows(IllegalArgumentException.class, () -> service.process(conflictingMessageId,
                "billing.quote.publish.v1", "quote-publish-key-1234", mapper.writeValueAsString(conflictingEnvelope)));

        verify(orcamentos, times(1)).save(any());
        verify(outbox, times(1)).save(any());
        verify(inbox, times(1)).save(any());
    }

    @Test
    void publicacaoRejeitaEnvelopeEPropostaInvalidosAntesDePersistir() {
        UUID osId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        UUID quoteId = UUID.randomUUID();
        UUID messageId = UUID.randomUUID();
        ObjectMapper mapper = new ObjectMapper();
        List<Map<String, Object>> badEnvelopes = new java.util.ArrayList<>();
        for (Map.Entry<String, ?> change : List.of(
                Map.entry("naturezaMensagem", "event"), Map.entry("versaoEsquema", 2),
                Map.entry("servicoOrigem", "execution"), Map.entry("tipoAgregado", "order"),
                Map.entry("idAgregado", UUID.randomUUID().toString()), Map.entry("chaveIdempotencia", "short"),
                Map.entry("versaoAgregado", 2), Map.entry("sequenciaPublicacao", 0),
                Map.entry("ocorridoEm", "invalid"))) {
            Map<String, Object> changed = envelopePublicacaoOrcamento(messageId, osId, branchId, quoteId);
            changed.put(change.getKey(), change.getValue());
            badEnvelopes.add(changed);
        }
        Map<String, Object> badRevision = envelopePublicacaoOrcamento(messageId, osId, branchId, quoteId);
        ((Map<String, Object>) badRevision.get("dados")).put("revisaoOrcamento", 0);
        badEnvelopes.add(badRevision);
        Map<String, Object> badType = envelopePublicacaoOrcamento(messageId, osId, branchId, quoteId);
        ((Map<String, Object>) badType.get("dados")).put("tipo", "ADDITIONAL");
        badEnvelopes.add(badType);
        Map<String, Object> badSource = envelopePublicacaoOrcamento(messageId, osId, branchId, quoteId);
        ((Map<String, Object>) ((Map<String, Object>) badSource.get("dados")).get("referenciaOrigem"))
                .put("revisao", 0);
        badEnvelopes.add(badSource);
        Map<String, Object> noLines = envelopePublicacaoOrcamento(messageId, osId, branchId, quoteId);
        ((Map<String, Object>) noLines.get("dados")).put("linhas", List.of());
        badEnvelopes.add(noLines);

        for (Map<String, Object> envelope : badEnvelopes) {
            String body;
            try {
                body = mapper.writeValueAsString(envelope);
            } catch (Exception exception) {
                throw new IllegalStateException(exception);
            }
            assertThrows(IllegalArgumentException.class,
                    () -> service.process(messageId, "billing.quote.publish.v1", "quote-publish-key-1234", body));
        }

        verify(orcamentos, never()).save(any());
        verifyNoInteractions(outbox);
    }

    @Test
    void publicacaoRejeitaPrecosDeReferenciaForaDoContrato() throws Exception {
        UUID osId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        UUID quoteId = UUID.randomUUID();
        UUID messageId = UUID.randomUUID();
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode valid = mapper.valueToTree(envelopePublicacaoOrcamento(messageId, osId, branchId, quoteId));
        List<ObjectNode> invalid = new java.util.ArrayList<>();
        for (String value : List.of("-1.00", "1.0", "1.000")) {
            ObjectNode changed = valid.deepCopy();
            ((ObjectNode) changed.path("dados").path("linhas").get(0))
                    .put("valorUnitarioReferencia", value);
            invalid.add(changed);
        }
        ObjectNode missing = valid.deepCopy();
        ((ObjectNode) missing.path("dados").path("linhas").get(0)).remove("valorUnitarioReferencia");
        invalid.add(missing);
        ObjectNode numeric = valid.deepCopy();
        ((ObjectNode) numeric.path("dados").path("linhas").get(0)).put("valorUnitarioReferencia", 428.00);
        invalid.add(numeric);

        for (ObjectNode envelope : invalid) {
            assertThrows(IllegalArgumentException.class, () -> service.process(UUID.randomUUID(),
                    "billing.quote.publish.v1", "quote-publish-key-1234", mapper.writeValueAsString(envelope)));
        }

        verify(orcamentos, never()).save(any());
        verifyNoInteractions(outbox);
    }

    @Test
    void publicacaoRejeitaFilialDivergenteEIdentidadeReutilizada() {
        UUID osId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        UUID quoteId = UUID.randomUUID();
        UUID messageId = UUID.randomUUID();
        when(identities.getOrCreate(osId, branchId))
                .thenReturn(new BillingOrderIdentity(91L, osId, UUID.randomUUID()));
        assertThrows(IllegalArgumentException.class, () -> service.process(messageId, "billing.quote.publish.v1",
                "quote-publish-key-1234", orcamentoPublicado(messageId, osId, branchId, quoteId)));

        when(identities.getOrCreate(osId, branchId))
                .thenReturn(new BillingOrderIdentity(91L, osId, branchId));
        when(orcamentos.findByIdOrcamento(quoteId)).thenReturn(Optional.of(new OrcamentoPersistenceEntity()));
        assertThrows(IllegalArgumentException.class, () -> service.process(UUID.randomUUID(),
                "billing.quote.publish.v1", "another-quote-key-1234", orcamentoPublicado(messageId, osId, branchId, quoteId)));
    }

    private static String orcamentoPublicado(UUID messageId, UUID osId, UUID branchId, UUID quoteId) {
        try {
            return new ObjectMapper().writeValueAsString(envelopePublicacaoOrcamento(messageId, osId, branchId, quoteId));
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static Map<String, Object> envelopePublicacaoOrcamento(UUID messageId, UUID osId, UUID branchId, UUID quoteId) {
        UUID diagnosisId = UUID.randomUUID();
        UUID sagaId = UUID.randomUUID();
        UUID correlationId = UUID.randomUUID();
        UUID causeId = UUID.randomUUID();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("idOrcamento", quoteId.toString());
        data.put("revisaoOrcamento", 1);
        data.put("tipo", "MAIN");
        data.put("referenciaOrigem", new LinkedHashMap<>(Map.of(
                "tipo", "DIAGNOSIS", "identificador", diagnosisId.toString(), "revisao", 1)));
        data.put("linhas", List.of(Map.of("descricao", "Ignition repair", "quantidade", 1,
                "valorUnitarioReferencia", "428.00", "moeda", "BRL")));
        Map<String, Object> envelope = new LinkedHashMap<>();
        envelope.put("naturezaMensagem", "command");
        envelope.put("tipoMensagem", "billing.quote.publish.v1");
        envelope.put("versaoEsquema", 1);
        envelope.put("idMensagem", messageId.toString());
        envelope.put("servicoOrigem", "atendimento");
        envelope.put("ordemServicoId", osId.toString());
        envelope.put("filialId", branchId.toString());
        envelope.put("idSaga", sagaId.toString());
        envelope.put("correlationId", correlationId.toString());
        envelope.put("idCausadora", causeId.toString());
        envelope.put("tipoAgregado", "quote");
        envelope.put("idAgregado", quoteId.toString());
        envelope.put("versaoAgregado", 1);
        envelope.put("sequenciaPublicacao", 1);
        envelope.put("ocorridoEm", "2026-12-21T12:00:00Z");
        envelope.put("chaveIdempotencia", "quote-publish-key-1234");
        envelope.put("dados", data);
        return envelope;
    }

    @Test
    void invalidCommandPropagatesSoTransactionRollsBack() {
        assertThrows(IllegalArgumentException.class, () -> service.process(UUID.randomUUID(),
                "billing.additional-quote.publish.v1", "k",
                publish("billing.additional-quote.publish.v1", "{\"proposta\":{}}")));
        verify(inbox, never()).save(any());
    }

    @Test
    void processesAdditionalQuoteAndIgnoresDuplicateAdditionalRequest() {
        var messageId = UUID.randomUUID();
        String json = publish("billing.additional-quote.publish.v1", """
                {"additionalRequestId":"add-1","proposta":{"linhas":[
                  {"descricao":"Bateria","quantidade":2,"valorUnitarioReferencia":"50"}]},
                 "cliente":{},"veiculo":{"ano":2020}}""");

        assertTrue(service.process(messageId, "billing.additional-quote.publish.v1", "k", json));

        verify(orcamentos).save(any());
        verify(sagaRefs).save(any());

        when(sagaRefs.findByAdditionalRequestId("add-1"))
                .thenReturn(Optional.of(new OrcamentoSagaRefEntity()));
        assertTrue(service.process(UUID.randomUUID(), "billing.additional-quote.publish.v1", "k2", json));
    }

    @Test
    void processesClosureAndRejectsMissingRequiredFields() {
        assertThrows(IllegalArgumentException.class, () -> service.process(UUID.randomUUID(),
                "billing.closure.freeze.v1", "k",
                "{\"ordemServicoId\":\"10\",\"payload\":{\"closureId\":\"\"}}"));

        String json = publish("billing.closure.freeze.v1",
                "{\"closureId\":\"c-1\",\"numeroOs\":\"OS-10\",\"adicionais\":[{\"additionalRequestId\":\"add-1\"},{}]}");
        assertTrue(service.process(UUID.randomUUID(), "billing.closure.freeze.v1", "k", json));
    }

    @Test
    void rejectsUnsupportedEnvelopeAndMalformedPayload() {
        assertThrows(IllegalArgumentException.class, () ->
                service.process(UUID.randomUUID(), "unsupported", "k", "{}"));
        assertThrows(IllegalArgumentException.class, () ->
                service.process(UUID.randomUUID(), "billing.quote.publish.v1", "k", "{invalid"));
        assertThrows(IllegalArgumentException.class, () ->
                service.process(UUID.randomUUID(), "billing.quote.publish.v1", "k",
                        "{\"ordemServicoId\":\"0\",\"payload\":{}}"));
    }

    @Test
    void principalQuoteUsesServicoIdsAndRejectsDuplicateVersion() {
        var existing = new OrcamentoPersistenceEntity();
        existing.setVersao(2);
        when(orcamentos.findTopByOrdemServicoIdAndTipoOrderByVersaoDesc(10L,
                com.autoflowbilling.domain.orcamento.TipoOrcamento.PRINCIPAL))
                .thenReturn(Optional.empty(), Optional.of(existing));

        String json = publish("billing.quote.publish.v1",
                "{\"numeroOs\":\"OS-10\",\"cliente\":{},\"veiculo\":{\"ano\":\"2020\"}," +
                        "\"servicoIds\":[7,8]}");
        assertTrue(service.process(UUID.randomUUID(), "billing.quote.publish.v1", "k", json));

        assertTrue(service.process(UUID.randomUUID(), "billing.quote.publish.v1", "k2", json));
        verify(orcamentos, times(1)).save(any());
    }
}
