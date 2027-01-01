package com.autoflowbilling.application.service;

import com.autoflowbilling.domain.orcamento.StatusOrcamento;
import com.autoflowbilling.domain.orcamento.TipoOrcamento;
import com.autoflowbilling.infrastructure.persistence.entity.integration.BillingInboxEntity;
import com.autoflowbilling.infrastructure.persistence.repository.BillingInboxRepository;
import com.autoflowbilling.infrastructure.persistence.repository.OrcamentoRepository;
import com.autoflowbilling.infrastructure.persistence.repository.BillingOrderIdentityRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK, properties = {
        "JWT_SECRET=integration-test-secret-that-is-long-enough",
        "CORS_ALLOWED_ORIGINS=http://localhost"
})
@Testcontainers
class BillingQuotePublicationIT {
    private static final String MESSAGE_TYPE = "billing.quote.publish.v1";

    @Container
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16.16-alpine3.24");

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private BillingInboxService service;

    @Autowired
    private BillingInboxRepository inboxRepository;

    @Autowired
    private OrcamentoRepository orcamentoRepository;

    @Autowired
    private BillingOrderIdentityRepository identityRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @Transactional
    void persistsQuoteLineAndOriginSnapshotThroughJpa() throws Exception {
        UUID osId = UUID.randomUUID();
        UUID filialId = UUID.randomUUID();
        UUID quoteId = UUID.randomUUID();
        UUID diagnosisId = UUID.randomUUID();
        UUID messageId = UUID.randomUUID();
        String key = "quote-publish-" + UUID.randomUUID();
        String payload = quoteMessage(messageId, osId, filialId, quoteId, diagnosisId, key,
                new BigDecimal("1.5"), "120.00");

        assertTrue(service.process(messageId, MESSAGE_TYPE, key, payload));

        var quote = orcamentoRepository.findByIdOrcamento(quoteId).orElseThrow();
        var line = quote.getServicos().getFirst();
        assertEquals(new BigDecimal("1.5"), line.getQuantidade());
        assertEquals(new BigDecimal("120.00"), line.getValorUnitario());
        assertEquals("BRL", line.getMoeda());
        assertEquals(0, new BigDecimal("180.00").compareTo(line.getValor()));
        assertEquals(0, new BigDecimal("180.00").compareTo(quote.getTotalGeral()));
        assertEquals(osId, quote.getOsId());
        assertEquals(quoteId, quote.getIdOrcamento());
        assertEquals(filialId, quote.getFilialId());
        assertEquals("DIAGNOSIS", quote.getReferenciaOrigemTipo());
        assertEquals(diagnosisId, quote.getReferenciaOrigemId());
        assertEquals(3, quote.getReferenciaOrigemRevisao());
        assertEquals("BRL", quote.getMoeda());
        assertEquals(filialId, identityRepository.findByOsId(osId).orElseThrow().getFilialId());
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from billing_quote_publication_idempotency where idempotency_key = ?",
                Integer.class, key));
    }

    @Test
    void simultaneousRetriesWithSameContentPersistOneQuoteAndOneOutboxEvent() throws Exception {
        UUID osId = UUID.randomUUID();
        UUID filialId = UUID.randomUUID();
        UUID quoteId = UUID.randomUUID();
        UUID diagnosisId = UUID.randomUUID();
        UUID firstMessageId = UUID.randomUUID();
        UUID secondMessageId = UUID.randomUUID();
        String key = "quote-publish-" + UUID.randomUUID();
        String firstPayload = quoteMessage(firstMessageId, osId, filialId, quoteId, diagnosisId, key,
                BigDecimal.ONE, "428.00");
        String secondPayload = quoteMessage(secondMessageId, osId, filialId, quoteId, diagnosisId, key,
                BigDecimal.ONE, "428.00");

        List<Boolean> results = runTogether(
                () -> service.process(firstMessageId, MESSAGE_TYPE, key, firstPayload),
                () -> service.process(secondMessageId, MESSAGE_TYPE, key, secondPayload));

        assertEquals(List.of(true, true), results);
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from orcamento where id_orcamento = ?", Integer.class, quoteId));
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from billing_outbox where tipo_mensagem = ? and chave_idempotencia = ?",
                Integer.class, "billing.quote.available.v1", "quote-available:" + quoteId + ":1"));
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from billing_inbox where tipo_mensagem = ? and chave_idempotencia = ?",
                Integer.class, MESSAGE_TYPE, key));
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from billing_quote_publication_idempotency where idempotency_key = ?",
                Integer.class, key));
    }

    @Test
    void concurrentReuseWithDifferentContentConflictsWithoutSecondQuote() throws Exception {
        UUID osId = UUID.randomUUID();
        UUID filialId = UUID.randomUUID();
        UUID quoteId = UUID.randomUUID();
        UUID diagnosisId = UUID.randomUUID();
        UUID firstMessageId = UUID.randomUUID();
        UUID secondMessageId = UUID.randomUUID();
        String key = "quote-publish-" + UUID.randomUUID();
        String firstPayload = quoteMessage(firstMessageId, osId, filialId, quoteId, diagnosisId, key,
                BigDecimal.ONE, "428.00");
        String conflictingPayload = quoteMessage(secondMessageId, osId, filialId, quoteId, diagnosisId, key,
                BigDecimal.ONE, "999.00");

        List<Future<Boolean>> results = submitTogether(
                () -> service.process(firstMessageId, MESSAGE_TYPE, key, firstPayload),
                () -> service.process(secondMessageId, MESSAGE_TYPE, key, conflictingPayload));

        int accepted = 0;
        int conflicts = 0;
        for (Future<Boolean> result : results) {
            try {
                assertTrue(result.get(20, TimeUnit.SECONDS));
                accepted++;
            } catch (ExecutionException exception) {
                assertInstanceOf(IllegalArgumentException.class, exception.getCause());
                conflicts++;
            }
        }
        assertEquals(1, accepted);
        assertEquals(1, conflicts);
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from orcamento where id_orcamento = ?", Integer.class, quoteId));
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from billing_outbox where tipo_mensagem = ? and chave_idempotencia like ?",
                Integer.class, "billing.quote.available.v1", "quote-available:" + quoteId + ":%"));
    }

    @Test
    void closureCanStillReuseItsKeyForReevaluation() {
        String key = "closure-key-" + UUID.randomUUID();
        inboxRepository.saveAndFlush(BillingInboxEntity.builder()
                .mensagemId(UUID.randomUUID()).tipoMensagem("billing.closure.freeze.v1")
                .chaveIdempotencia(key).payloadJson("first closure evaluation").build());
        inboxRepository.saveAndFlush(BillingInboxEntity.builder()
                .mensagemId(UUID.randomUUID()).tipoMensagem("billing.closure.freeze.v1")
                .chaveIdempotencia(key).payloadJson("reevaluated closure").build());

        assertEquals(2, jdbcTemplate.queryForObject(
                "select count(*) from billing_inbox where tipo_mensagem = ? and chave_idempotencia = ?",
                Integer.class, "billing.closure.freeze.v1", key));
    }

    private List<Boolean> runTogether(CallableWithBoolean first, CallableWithBoolean second) throws Exception {
        List<Future<Boolean>> results = submitTogether(first, second);
        return List.of(results.getFirst().get(20, TimeUnit.SECONDS), results.getLast().get(20, TimeUnit.SECONDS));
    }

    private List<Future<Boolean>> submitTogether(CallableWithBoolean first, CallableWithBoolean second) {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CyclicBarrier barrier = new CyclicBarrier(2);
        List<Future<Boolean>> results = new ArrayList<>();
        results.add(executor.submit(() -> {
            barrier.await(10, TimeUnit.SECONDS);
            return first.call();
        }));
        results.add(executor.submit(() -> {
            barrier.await(10, TimeUnit.SECONDS);
            return second.call();
        }));
        executor.shutdown();
        return results;
    }

    private static String quoteMessage(UUID messageId, UUID osId, UUID filialId, UUID quoteId, UUID diagnosisId,
                                       String key, BigDecimal quantity, String unitAmount) throws Exception {
        Map<String, Object> source = Map.of(
                "tipo", "DIAGNOSIS", "identificador", diagnosisId.toString(), "revisao", 3);
        Map<String, Object> line = Map.of(
                "descricao", "Reparo de ignição", "quantidade", quantity,
                "valorUnitarioReferencia", unitAmount, "moeda", "BRL");
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("idOrcamento", quoteId.toString());
        data.put("revisaoOrcamento", 1);
        data.put("tipo", "MAIN");
        data.put("referenciaOrigem", source);
        data.put("linhas", List.of(line));
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("naturezaMensagem", "command");
        message.put("tipoMensagem", MESSAGE_TYPE);
        message.put("versaoEsquema", 1);
        message.put("idMensagem", messageId.toString());
        message.put("servicoOrigem", "atendimento");
        message.put("ordemServicoId", osId.toString());
        message.put("filialId", filialId.toString());
        message.put("correlationId", stableId(quoteId, "correlation").toString());
        message.put("idCausadora", stableId(quoteId, "cause").toString());
        message.put("idSaga", stableId(quoteId, "saga").toString());
        message.put("chaveIdempotencia", key);
        message.put("tipoAgregado", "quote");
        message.put("idAgregado", quoteId.toString());
        message.put("versaoAgregado", 1);
        message.put("sequenciaPublicacao", 1);
        message.put("ocorridoEm", "2026-12-21T12:00:00Z");
        message.put("dados", data);
        return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(message);
    }

    private static UUID stableId(UUID quoteId, String purpose) {
        return UUID.nameUUIDFromBytes((quoteId + ":" + purpose).getBytes(StandardCharsets.UTF_8));
    }

    @FunctionalInterface
    private interface CallableWithBoolean {
        boolean call() throws Exception;
    }
}
