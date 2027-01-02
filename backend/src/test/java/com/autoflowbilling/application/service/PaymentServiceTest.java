package com.autoflowbilling.application.service;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.gateway.MercadoPagoGateway;
import com.autoflowbilling.domain.billing.AttemptStatus;
import com.autoflowbilling.domain.billing.PaymentStatus;
import com.autoflowbilling.domain.orcamento.StatusOrcamento;
import com.autoflowbilling.infrastructure.persistence.entity.billing.BillingObligationEntity;
import com.autoflowbilling.infrastructure.persistence.entity.billing.PaymentAttemptEntity;
import com.autoflowbilling.infrastructure.persistence.entity.orcamento.OrcamentoPersistenceEntity;
import com.autoflowbilling.infrastructure.persistence.repository.BillingObligationRepository;
import com.autoflowbilling.infrastructure.persistence.repository.OrcamentoRepository;
import com.autoflowbilling.infrastructure.persistence.repository.PaymentAttemptRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PaymentServiceTest {
    private BillingObligationRepository obligations;
    private PaymentAttemptRepository attempts;
    private OrcamentoRepository orcamentos;
    private MercadoPagoGateway gateway;
    private PaymentService service;

    @BeforeEach
    void setUp() {
        obligations = mock(BillingObligationRepository.class);
        attempts = mock(PaymentAttemptRepository.class);
        orcamentos = mock(OrcamentoRepository.class);
        gateway = mock(MercadoPagoGateway.class);
        service = new PaymentService(obligations, attempts, orcamentos, gateway, new ObjectMapper(),
                Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC),
                "https://example.test/notify", "TOKEN-APPROVED");
    }

    private BillingObligationEntity obligation(PaymentStatus status) {
        return BillingObligationEntity.builder().id(20L).ordemServicoId(10L)
                .valor(new BigDecimal("150.00")).moeda("BRL").status(status).build();
    }

    @Test
    void startAttemptReturnsExistingIdempotentAttempt() {
        var obligation = obligation(PaymentStatus.PENDENTE);
        var existing = PaymentAttemptEntity.builder().id(30L).status(AttemptStatus.CONFIRMED)
                .externalPaymentId("pay-1").build();
        when(obligations.findByOrdemServicoId(10L)).thenReturn(Optional.of(obligation));
        when(attempts.findByObligationIdAndAttemptKey(20L, "key-1")).thenReturn(Optional.of(existing));

        var response = service.startAttempt(10L, "key-1", null);

        assertEquals("30", response.get("attemptId"));
        assertEquals("CONFIRMED", response.get("status"));
        assertEquals("pay-1", response.get("externalPaymentId"));
        verify(attempts, never()).save(any());
    }

    @Test
    void startAttemptRejectsConfirmedObligation() {
        when(obligations.findByOrdemServicoId(10L)).thenReturn(Optional.of(obligation(PaymentStatus.CONFIRMED)));

        assertThrows(ApplicationException.class,
                () -> service.startAttempt(10L, "key-1", null));
    }

    @Test
    void startAttemptRejectsPendingOrUnknownAttempt() {
        var obligation = obligation(PaymentStatus.PENDENTE);
        when(obligations.findByOrdemServicoId(10L)).thenReturn(Optional.of(obligation));
        when(attempts.findByObligationIdAndAttemptKey(20L, "key-1")).thenReturn(Optional.empty());
        when(attempts.findByObligationId(20L)).thenReturn(List.of(
                PaymentAttemptEntity.builder().status(AttemptStatus.PENDENTE).build()));

        assertThrows(ApplicationException.class,
                () -> service.startAttempt(10L, "key-1", null));
    }

    @Test
    void startAttemptCreatesApprovedPaymentAndConfirmsObligation() {
        var obligation = obligation(PaymentStatus.PENDENTE);
        when(obligations.findByOrdemServicoId(10L)).thenReturn(Optional.of(obligation));
        when(attempts.findByObligationIdAndAttemptKey(20L, "key-1")).thenReturn(Optional.empty());
        when(attempts.findByObligationId(20L)).thenReturn(List.of(
                PaymentAttemptEntity.builder().status(AttemptStatus.DECLINED).build()));
        when(attempts.save(any())).thenAnswer(invocation -> {
            PaymentAttemptEntity attempt = invocation.getArgument(0);
            if (attempt.getId() == null) attempt.setId(31L);
            return attempt;
        });
        when(gateway.createPayment(eq("key-1"), any())).thenReturn(
                Map.of("id", 99L, "status", "approved"));

        var response = service.startAttempt(10L, "key-1",
                new PaymentService.CardData("CUSTOM", "visa", 3));

        assertEquals("CONFIRMED", response.get("status"));
        assertEquals("99", response.get("externalPaymentId"));
        assertEquals(PaymentStatus.CONFIRMED, obligation.getStatus());
        verify(obligations).save(obligation);
    }

    @Test
    void startAttemptPreservesPendingProviderOutcome() {
        var obligation = obligation(PaymentStatus.PENDENTE);
        when(obligations.findByOrdemServicoId(10L)).thenReturn(Optional.of(obligation));
        when(attempts.findByObligationIdAndAttemptKey(20L, "key-pending")).thenReturn(Optional.empty());
        when(attempts.findByObligationId(20L)).thenReturn(List.of());
        when(attempts.save(any())).thenAnswer(invocation -> {
            var attempt = (PaymentAttemptEntity) invocation.getArgument(0);
            attempt.setId(40L);
            return attempt;
        });
        when(gateway.createPayment(eq("key-pending"), any())).thenReturn(
                Map.of("id", "pay-pending", "status", "in_process"));

        var response = service.startAttempt(10L, "key-pending", null);

        assertEquals("PENDENTE", response.get("status"));
        assertEquals(PaymentStatus.PENDENTE, obligation.getStatus());
        verify(gateway).createPayment(eq("key-pending"), any());
    }

    @Test
    void startAttemptHandlesProviderExceptionAsUnknown() {
        var obligation = obligation(PaymentStatus.PENDENTE);
        when(obligations.findByOrdemServicoId(10L)).thenReturn(Optional.of(obligation));
        when(attempts.findByObligationIdAndAttemptKey(20L, "key-1")).thenReturn(Optional.empty());
        when(attempts.findByObligationId(20L)).thenReturn(List.of());
        when(attempts.save(any())).thenAnswer(invocation -> {
            PaymentAttemptEntity attempt = invocation.getArgument(0);
            attempt.setId(32L);
            return attempt;
        });
        when(gateway.createPayment(eq("key-1"), any())).thenThrow(new IllegalStateException("provider"));

        var response = service.startAttempt(10L, "key-1", null);

        assertEquals("DESCONHECIDO", response.get("status"));
        assertEquals(PaymentStatus.DESCONHECIDO, obligation.getStatus());
        verify(obligations).save(obligation);
    }

    @Test
    void reconcileTerminalAttemptIsIdempotent() {
        var attempt = PaymentAttemptEntity.builder().id(33L).status(AttemptStatus.DECLINED).build();
        when(attempts.findById(33L)).thenReturn(Optional.of(attempt));

        var response = service.reconcile(33L);

        assertEquals("DECLINED", response.get("status"));
        verifyNoInteractions(gateway);
    }

    @Test
    void reconcileNotFoundAndMissingPayment() {
        when(attempts.findById(34L)).thenReturn(Optional.empty());
        assertThrows(ApplicationException.class, () -> service.reconcile(34L));

        var attempt = PaymentAttemptEntity.builder().id(35L).obligationId(20L)
                .attemptKey("key-1").status(AttemptStatus.PENDENTE).build();
        when(attempts.findById(35L)).thenReturn(Optional.of(attempt));
        var obligation = obligation(PaymentStatus.PENDENTE);
        when(obligations.findById(20L)).thenReturn(Optional.of(obligation));
        when(gateway.findPayment("key-1")).thenReturn(Optional.empty());

        var response = service.reconcile(35L);

        assertEquals("DESCONHECIDO", response.get("status"));
        assertEquals(AttemptStatus.DESCONHECIDO, attempt.getStatus());
        assertEquals(PaymentStatus.DESCONHECIDO, obligation.getStatus());
        verify(obligations).save(obligation);
    }

    @Test
    void reconcileRejectedPaymentDeclinesAttempt() {
        var attempt = PaymentAttemptEntity.builder().id(36L).obligationId(20L)
                .attemptKey("key-1").status(AttemptStatus.PENDENTE).build();
        var obligation = obligation(PaymentStatus.PENDENTE);
        when(attempts.findById(36L)).thenReturn(Optional.of(attempt));
        when(obligations.findById(20L)).thenReturn(Optional.of(obligation));
        when(gateway.findPayment("key-1")).thenReturn(Optional.of(
                Map.of("id", "pay-2", "status", "rejected")));

        var response = service.reconcile(36L);

        assertEquals("DECLINED", response.get("status"));
        assertEquals(PaymentStatus.PENDENTE, obligation.getStatus());
    }

    @Test
    void reconcilePendingPaymentKeepsSameAttemptPending() {
        var attempt = PaymentAttemptEntity.builder().id(41L).obligationId(20L)
                .attemptKey("key-pending").status(AttemptStatus.PENDENTE).build();
        var obligation = obligation(PaymentStatus.PENDENTE);
        when(attempts.findById(41L)).thenReturn(Optional.of(attempt));
        when(obligations.findById(20L)).thenReturn(Optional.of(obligation));
        when(gateway.findPayment("key-pending")).thenReturn(Optional.of(
                Map.of("id", "pay-pending", "status", "in_process")));

        var response = service.reconcile(41L);

        assertEquals("PENDENTE", response.get("status"));
        assertEquals(AttemptStatus.PENDENTE, attempt.getStatus());
        assertEquals(PaymentStatus.PENDENTE, obligation.getStatus());
        verify(gateway).findPayment("key-pending");
    }

    @Test
    void reconcileUnknownAttemptByItsOriginalIdempotencyKey() {
        var attempt = PaymentAttemptEntity.builder().id(42L).obligationId(20L)
                .attemptKey("key-unknown").status(AttemptStatus.DESCONHECIDO).build();
        var obligation = obligation(PaymentStatus.DESCONHECIDO);
        when(attempts.findById(42L)).thenReturn(Optional.of(attempt));
        when(obligations.findById(20L)).thenReturn(Optional.of(obligation));
        when(gateway.findPayment("key-unknown")).thenReturn(Optional.of(
                Map.of("id", "pay-found", "status", "approved")));

        var response = service.reconcile(42L);

        assertEquals("CONFIRMED", response.get("status"));
        assertEquals(AttemptStatus.CONFIRMED, attempt.getStatus());
        assertEquals(PaymentStatus.CONFIRMED, obligation.getStatus());
        assertEquals("pay-found", attempt.getExternalPaymentId());
        verify(gateway).findPayment("key-unknown");
    }

    @Test
    void buildPaymentRequestIncludesApprovedOrcamentoPayer() {
        var orcamento = new OrcamentoPersistenceEntity();
        orcamento.setStatus(StatusOrcamento.APROVADO);
        var cliente = new com.autoflowbilling.infrastructure.persistence.entity.orcamento.ClienteOrcamentoSnapshotPersistenceEntity();
        cliente.setEmail("ana@example.test");
        cliente.setCpfCnpj("123.456.789-00");
        orcamento.setCliente(cliente);
        when(orcamentos.findAllByOrdemServicoId(10L)).thenReturn(List.of(orcamento));
        var obligation = obligation(PaymentStatus.PENDENTE);
        when(obligations.findByOrdemServicoId(10L)).thenReturn(Optional.of(obligation));
        when(attempts.findByObligationIdAndAttemptKey(20L, "key-1")).thenReturn(Optional.empty());
        when(attempts.findByObligationId(20L)).thenReturn(List.of());
        when(attempts.save(any())).thenAnswer(invocation -> {
            ((PaymentAttemptEntity) invocation.getArgument(0)).setId(37L);
            return invocation.getArgument(0);
        });
        when(gateway.createPayment(eq("key-1"), argThat(body ->
                body.get("payer") instanceof Map<?, ?> payer
                        && "ana@example.test".equals(payer.get("email"))
                        && "https://example.test/notify".equals(body.get("notification_url")))))
                .thenReturn(Map.of("status", "cancelled"));

        var response = service.startAttempt(10L, "key-1", null);

        assertEquals("DECLINED", response.get("status"));
    }

    @Test
    void reconcileRejectsMissingObligationAndHandlesUnknownProviderStatus() {
        var attempt = PaymentAttemptEntity.builder().id(38L).obligationId(20L)
                .attemptKey("key").status(AttemptStatus.PENDENTE).build();
        when(attempts.findById(38L)).thenReturn(Optional.of(attempt));
        when(obligations.findById(20L)).thenReturn(Optional.empty());
        assertThrows(ApplicationException.class, () -> service.reconcile(38L));

        var obligation = obligation(PaymentStatus.PENDENTE);
        when(obligations.findById(20L)).thenReturn(Optional.of(obligation));
        when(gateway.findPayment("key")).thenReturn(Optional.of(Map.of("status", "pending")));
        var response = service.reconcile(38L);
        assertEquals("PENDENTE", response.get("status"));
        assertEquals(PaymentStatus.PENDENTE, obligation.getStatus());
        assertNull(attempt.getExternalPaymentId());
    }

    @Test
    void startAttemptHandlesRejectedProviderAndNullPayerFields() {
        var obligation = obligation(PaymentStatus.PENDENTE);
        when(obligations.findByOrdemServicoId(10L)).thenReturn(Optional.of(obligation));
        when(attempts.findByObligationIdAndAttemptKey(20L, "key")).thenReturn(Optional.empty());
        when(attempts.findByObligationId(20L)).thenReturn(List.of());
        when(attempts.save(any())).thenAnswer(invocation -> {
            var attempt = (PaymentAttemptEntity) invocation.getArgument(0);
            attempt.setId(39L);
            return attempt;
        });
        when(gateway.createPayment(eq("key"), any())).thenReturn(Map.of("status", "rejected"));

        var response = service.startAttempt(10L, "key",
                new PaymentService.CardData(null, null, null));

        assertEquals("DECLINED", response.get("status"));
        assertEquals(PaymentStatus.PENDENTE, obligation.getStatus());
    }
}
