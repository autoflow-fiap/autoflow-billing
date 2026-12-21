package com.autoflowbilling.application.service;

import com.autoflowbilling.domain.billing.ClosureStatus;
import com.autoflowbilling.domain.billing.PaymentStatus;
import com.autoflowbilling.domain.orcamento.StatusOrcamento;
import com.autoflowbilling.domain.orcamento.TipoOrcamento;
import com.autoflowbilling.infrastructure.persistence.entity.billing.BillingClosureEntity;
import com.autoflowbilling.infrastructure.persistence.entity.billing.BillingObligationEntity;
import com.autoflowbilling.infrastructure.persistence.entity.integration.BillingOutboxEntity;
import com.autoflowbilling.infrastructure.persistence.entity.orcamento.OrcamentoPersistenceEntity;
import com.autoflowbilling.infrastructure.persistence.entity.orcamento.OrcamentoSagaRefEntity;
import com.autoflowbilling.infrastructure.persistence.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import com.autoflowbilling.domain.billing.FinancialState;
import com.autoflowbilling.domain.billing.AttemptStatus;
import com.autoflowbilling.infrastructure.persistence.entity.billing.PaymentAttemptEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BillingClosureServiceTest {
    private BillingClosureRepository closures;
    private BillingObligationRepository obligations;
    private BillingOutboxRepository outbox;
    private OrcamentoRepository orcamentos;
    private OrcamentoSagaRefRepository sagaRefs;
    private PaymentAttemptRepository attempts;
    private BillingClosureService service;

    @BeforeEach
    void setUp() {
        closures = mock(BillingClosureRepository.class);
        obligations = mock(BillingObligationRepository.class);
        outbox = mock(BillingOutboxRepository.class);
        orcamentos = mock(OrcamentoRepository.class);
        sagaRefs = mock(OrcamentoSagaRefRepository.class);
        attempts = mock(PaymentAttemptRepository.class);
        service = new BillingClosureService(closures, obligations, outbox, orcamentos, sagaRefs,
                attempts, new ObjectMapper(),
                Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC));
    }

    private static OrcamentoPersistenceEntity orcamento(TipoOrcamento tipo, StatusOrcamento status, String total) {
        var entity = new OrcamentoPersistenceEntity();
        entity.setTipo(tipo);
        entity.setStatus(status);
        entity.setTotalGeral(new BigDecimal(total));
        return entity;
    }

    private static BillingClosureService.FreezeCommand command(String closureId, Set<String> adicionais) {
        return new BillingClosureService.FreezeCommand(closureId, 10L, "OS-10", "hash", adicionais,
                "saga-1", "corr-1", UUID.randomUUID());
    }

    @Test
    void definitiveResultIsNotReevaluated() {
        when(closures.findById("c1")).thenReturn(Optional.of(
                BillingClosureEntity.builder().closureId("c1").status(ClosureStatus.CONFIRMED).build()));

        assertEquals(ClosureStatus.CONFIRMED, service.freeze(command("c1", Set.of())));

        verify(closures, never()).save(any());
        verify(outbox, never()).save(any());
    }

    @Test
    void confirmsWithApprovedTotalAndPublishesFactWithSagaIdentity() throws Exception {
        when(closures.findById("c2")).thenReturn(Optional.empty());
        when(orcamentos.findAllByOrdemServicoId(10L)).thenReturn(List.of(
                orcamento(TipoOrcamento.PRINCIPAL, StatusOrcamento.APROVADO, "428.00"),
                orcamento(TipoOrcamento.COMPLEMENTAR, StatusOrcamento.APROVADO, "120.00"),
                orcamento(TipoOrcamento.COMPLEMENTAR, StatusOrcamento.REPROVADO, "50.00")));
        when(sagaRefs.findByAdditionalRequestId("add-1")).thenReturn(Optional.of(new OrcamentoSagaRefEntity()));
        when(obligations.findByOrdemServicoId(10L)).thenReturn(Optional.empty());

        assertEquals(ClosureStatus.CONFIRMED, service.freeze(command("c2", Set.of("add-1"))));

        verify(obligations).save(argThat(o -> new BigDecimal("548.00").compareTo(o.getValor()) == 0
                && o.getStatus() == PaymentStatus.PENDENTE));
        var captor = org.mockito.ArgumentCaptor.forClass(BillingOutboxEntity.class);
        verify(outbox).save(captor.capture());
        var fact = new ObjectMapper().readTree(captor.getValue().getPayloadJson());
        assertEquals("billing.closure.confirmed.v1", fact.path("tipoMensagem").asText());
        assertEquals("10", fact.path("ordemServicoId").asText());
        assertEquals("billing", fact.path("servicoOrigem").asText());
        assertEquals("saga-1", fact.path("sagaId").asText());
        assertEquals(captor.getValue().getMensagemId().toString(), fact.path("mensagemId").asText());
    }

    @Test
    void pendingAdditionalDefersThenReevaluationConfirmsOnRetry() {
        var deferred = BillingClosureEntity.builder().closureId("c3").ordemServicoId(10L)
                .status(ClosureStatus.DEFERRED).build();
        when(closures.findById("c3")).thenReturn(Optional.empty(), Optional.of(deferred));
        when(obligations.findByOrdemServicoId(10L)).thenReturn(Optional.empty());
        var principal = orcamento(TipoOrcamento.PRINCIPAL, StatusOrcamento.APROVADO, "100.00");
        var adicional = orcamento(TipoOrcamento.COMPLEMENTAR, StatusOrcamento.DISPONIVEL, "30.00");
        when(orcamentos.findAllByOrdemServicoId(10L)).thenReturn(List.of(principal, adicional));

        assertEquals(ClosureStatus.DEFERRED, service.freeze(command("c3", Set.of())));
        verify(obligations, never()).save(any());

        adicional.setStatus(StatusOrcamento.APROVADO);
        assertEquals(ClosureStatus.CONFIRMED, service.freeze(command("c3", Set.of())));
        verify(obligations).save(any(BillingObligationEntity.class));
        verify(outbox, times(2)).save(any());
    }

    @Test
    void additionalStillInTransitDefers() {
        when(closures.findById("c4")).thenReturn(Optional.empty());
        when(orcamentos.findAllByOrdemServicoId(10L)).thenReturn(List.of(
                orcamento(TipoOrcamento.PRINCIPAL, StatusOrcamento.APROVADO, "100.00")));
        when(sagaRefs.findByAdditionalRequestId("add-9")).thenReturn(Optional.empty());

        assertEquals(ClosureStatus.DEFERRED, service.freeze(command("c4", Set.of("add-9"))));
    }

    @Test
    void unapprovedMainQuoteConflictsWithoutObligation() {
        when(closures.findById("c5")).thenReturn(Optional.empty());
        when(orcamentos.findAllByOrdemServicoId(10L)).thenReturn(List.of(
                orcamento(TipoOrcamento.PRINCIPAL, StatusOrcamento.REPROVADO, "100.00")));

        assertEquals(ClosureStatus.CONFLICTED, service.freeze(command("c5", Set.of())));
        verify(obligations, never()).save(any());
    }

    @Test
    void financialStateReturnsNotCreatedAndConfirmed() {
        when(obligations.findByOrdemServicoId(10L)).thenReturn(Optional.empty());
        var notCreated = service.financialState(10L);
        assertEquals(PaymentStatus.PENDENTE, notCreated.status());
        assertNull(notCreated.obligationId());

        var obligation = BillingObligationEntity.builder().id(20L).ordemServicoId(10L)
                .status(PaymentStatus.CONFIRMED).build();
        when(obligations.findByOrdemServicoId(10L)).thenReturn(Optional.of(obligation));
        var state = service.financialState(10L);
        assertEquals(PaymentStatus.CONFIRMED, state.status());
        assertEquals("20", state.obligationId());
    }

    @Test
    void financialStateElevatesPendingWithUnknownAttempt() {
        var obligation = BillingObligationEntity.builder().id(21L).ordemServicoId(10L)
                .status(PaymentStatus.PENDENTE).build();
        when(obligations.findByOrdemServicoId(10L)).thenReturn(Optional.of(obligation));
        when(attempts.findByObligationId(21L)).thenReturn(List.of(
                PaymentAttemptEntity.builder().status(AttemptStatus.DESCONHECIDO).build()));

        var state = service.financialState(10L);

        assertEquals(PaymentStatus.DESCONHECIDO, state.status());
    }
}
