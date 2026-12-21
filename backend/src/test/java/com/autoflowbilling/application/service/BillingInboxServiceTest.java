package com.autoflowbilling.application.service;

import com.autoflowbilling.infrastructure.persistence.entity.integration.BillingInboxEntity;
import com.autoflowbilling.infrastructure.persistence.entity.integration.BillingOutboxEntity;
import com.autoflowbilling.infrastructure.persistence.entity.orcamento.OrcamentoPersistenceEntity;
import com.autoflowbilling.infrastructure.persistence.mapper.OrcamentoPersistenceMapper;
import com.autoflowbilling.infrastructure.persistence.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BillingInboxServiceTest {
    private BillingInboxRepository inbox;
    private OrcamentoRepository orcamentos;
    private OrcamentoSagaRefRepository sagaRefs;
    private BillingOutboxRepository outbox;
    private BillingInboxService service;

    @BeforeEach
    void setUp() {
        inbox = mock(BillingInboxRepository.class);
        orcamentos = mock(OrcamentoRepository.class);
        sagaRefs = mock(OrcamentoSagaRefRepository.class);
        outbox = mock(BillingOutboxRepository.class);
        service = new BillingInboxService(inbox, new ObjectMapper(),
                Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC),
                mock(BillingClosureService.class), orcamentos, new OrcamentoPersistenceMapper(),
                sagaRefs, outbox);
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
                .mensagemId(messageId).processadoEm(java.time.LocalDateTime.now()).build()));

        assertTrue(service.process(messageId, "billing.quote.publish.v1", "k", "{}"));

        verifyNoInteractions(orcamentos, outbox);
    }

    @Test
    void invalidCommandPropagatesSoTransactionRollsBack() {
        assertThrows(IllegalArgumentException.class, () -> service.process(UUID.randomUUID(),
                "billing.additional-quote.publish.v1", "k",
                publish("billing.additional-quote.publish.v1", "{\"proposta\":{}}")));
        verify(inbox, never()).save(any());
    }
}
