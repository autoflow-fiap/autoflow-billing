package com.autoflowbilling.application.service;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.input.orcamento.OrcamentoFiltro;
import com.autoflowbilling.domain.orcamento.StatusOrcamento;
import com.autoflowbilling.domain.orcamento.TipoOrcamento;
import com.autoflowbilling.infrastructure.persistence.entity.integration.BillingOutboxEntity;
import com.autoflowbilling.infrastructure.persistence.entity.orcamento.ClienteOrcamentoSnapshotPersistenceEntity;
import com.autoflowbilling.infrastructure.persistence.entity.orcamento.OrcamentoPersistenceEntity;
import com.autoflowbilling.infrastructure.persistence.entity.orcamento.OrcamentoSagaRefEntity;
import com.autoflowbilling.infrastructure.persistence.entity.orcamento.VeiculoOrcamentoSnapshotPersistenceEntity;
import com.autoflowbilling.infrastructure.persistence.mapper.OrcamentoPersistenceMapper;
import com.autoflowbilling.infrastructure.persistence.repository.BillingOutboxRepository;
import com.autoflowbilling.infrastructure.persistence.repository.OrcamentoRepository;
import com.autoflowbilling.infrastructure.persistence.repository.OrcamentoSagaRefRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrcamentoServiceTest {
    private OrcamentoRepository repository;
    private BillingOutboxRepository outbox;
    private OrcamentoSagaRefRepository sagaRefs;
    private OrcamentoService service;

    @BeforeEach
    void setUp() throws Exception {
        repository = mock(OrcamentoRepository.class);
        outbox = mock(BillingOutboxRepository.class);
        sagaRefs = mock(OrcamentoSagaRefRepository.class);
        service = new OrcamentoService(repository, new OrcamentoPersistenceMapper(),
                Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC),
                outbox, new ObjectMapper(), sagaRefs);
    }

    private OrcamentoPersistenceEntity entity(StatusOrcamento status) {
        var cliente = new ClienteOrcamentoSnapshotPersistenceEntity();
        cliente.setNome("Ana");
        cliente.setCpfCnpj("12345678900");
        cliente.setEmail("ana@example.test");
        var veiculo = new VeiculoOrcamentoSnapshotPersistenceEntity();
        veiculo.setPlaca("ABC1D23");
        var entity = new OrcamentoPersistenceEntity();
        entity.setId(1L);
        entity.setOrdemServicoId(10L);
        entity.setNumeroOs("OS-10");
        entity.setTipo(TipoOrcamento.PRINCIPAL);
        entity.setVersao(1);
        entity.setStatus(status);
        entity.setCriadoEm(LocalDateTime.parse("2025-12-01T00:00:00"));
        entity.setCliente(cliente);
        entity.setVeiculo(veiculo);
        return entity;
    }

    @Test
    void listarAndBuscar() {
        when(repository.findAll(any(Specification.class))).thenReturn(List.of(entity(StatusOrcamento.DISPONIVEL)));
        assertEquals(1, service.listar(new OrcamentoFiltro(null, null, null, null, null, null)).size());

        when(repository.findById(1L)).thenReturn(Optional.of(entity(StatusOrcamento.DISPONIVEL)));
        assertEquals(1L, service.buscar(1L).getId());

        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ApplicationException.class, () -> service.buscar(99L));
    }

    @Test
    void aprovarPublishesDecisionAndIsIdempotentWhenApproved() {
        var entity = entity(StatusOrcamento.DISPONIVEL);
        when(repository.findByIdForUpdate(1L)).thenReturn(Optional.of(entity));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var approved = service.aprovar(1L, " Ana ", "key-1");

        assertEquals(StatusOrcamento.APROVADO, approved.getStatus());
        assertEquals("Ana", approved.getAssinaturaNome());
        verify(outbox).save(any(BillingOutboxEntity.class));

        entity.setStatus(StatusOrcamento.APROVADO);
        assertEquals(StatusOrcamento.APROVADO, service.aprovar(1L, "Ana", "key-1").getStatus());
    }

    @Test
    void aprovarRejectsInvalidStateAndSignature() {
        when(repository.findByIdForUpdate(1L)).thenReturn(Optional.of(entity(StatusOrcamento.REPROVADO)));
        assertThrows(ApplicationException.class, () -> service.aprovar(1L, "Ana", null));

        var available = entity(StatusOrcamento.DISPONIVEL);
        when(repository.findByIdForUpdate(2L)).thenReturn(Optional.of(available));
        available.setId(2L);
        assertThrows(ApplicationException.class, () -> service.aprovar(2L, "x".repeat(121), null));
    }

    @Test
    void recusarPublishesReasonAndRejectsLongReason() {
        var entity = entity(StatusOrcamento.DISPONIVEL);
        when(repository.findByIdForUpdate(1L)).thenReturn(Optional.of(entity));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var refused = service.recusar(1L, "  Preco alto  ", " Ana ", "key-2");

        assertEquals(StatusOrcamento.REPROVADO, refused.getStatus());
        assertEquals("Preco alto", refused.getRecusaMotivo());
        ArgumentCaptor<BillingOutboxEntity> captor = ArgumentCaptor.forClass(BillingOutboxEntity.class);
        verify(outbox).save(captor.capture());
        assertTrue(captor.getValue().getPayloadJson().contains("REJECT"));

        var available = entity(StatusOrcamento.DISPONIVEL);
        when(repository.findByIdForUpdate(3L)).thenReturn(Optional.of(available));
        assertThrows(ApplicationException.class,
                () -> service.recusar(3L, "x".repeat(501), "Ana", null));
    }

    @Test
    void decisaoDeOrcamentoPublicaCompromissoCanonicoParaAtendimento() throws Exception {
        var quote = entity(StatusOrcamento.DISPONIVEL);
        UUID osId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        UUID quoteId = UUID.randomUUID();
        quote.setOsId(osId);
        quote.setFilialId(branchId);
        quote.setIdOrcamento(quoteId);
        when(repository.findByIdForUpdate(1L)).thenReturn(Optional.of(quote));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(sagaRefs.findById(1L)).thenReturn(Optional.of(OrcamentoSagaRefEntity.builder()
                .orcamentoId(1L).sagaId(UUID.randomUUID().toString()).correlationId(UUID.randomUUID().toString()).build()));

        service.aprovar(1L, "Ana", "approval-key-001");

        ArgumentCaptor<BillingOutboxEntity> captor = ArgumentCaptor.forClass(BillingOutboxEntity.class);
        verify(outbox).save(captor.capture());
        var event = new ObjectMapper().readTree(captor.getValue().getPayloadJson());
        assertEquals("event", event.path("naturezaMensagem").asText());
        assertEquals("billing.quote.decision-recorded.v1", event.path("tipoMensagem").asText());
        assertEquals(osId.toString(), event.path("ordemServicoId").asText());
        assertEquals(branchId.toString(), event.path("filialId").asText());
        assertEquals(quoteId.toString(), event.path("dados").path("idOrcamento").asText());
        assertEquals("APPROVE", event.path("dados").path("decisao").asText());
        UUID.fromString(event.path("dados").path("idCompromisso").asText());
        assertEquals(event.path("dados").path("idOrcamento").asText(), event.path("idAgregado").asText());
    }

    @Test
    void buscarPorTokenValidatesHashExpiryAndPresence() throws Exception {
        var entity = entity(StatusOrcamento.DISPONIVEL);
        entity.setPublicTokenExpiraEm(LocalDateTime.parse("2026-01-02T00:00:00"));
        var digest = MessageDigest.getInstance("SHA-256").digest("secret".getBytes(StandardCharsets.UTF_8));
        entity.setPublicTokenHash(HexFormat.of().formatHex(digest));
        when(repository.findById(1L)).thenReturn(Optional.of(entity));

        assertEquals(1L, service.buscarPorToken(1L, "secret").getId());
        assertThrows(ApplicationException.class, () -> service.buscarPorToken(1L, "wrong"));

        entity.setPublicTokenExpiraEm(LocalDateTime.parse("2025-12-31T00:00:00"));
        assertThrows(ApplicationException.class, () -> service.buscarPorToken(1L, "secret"));
    }

    @Test
    void approvesAndRejectsAlreadyTerminalStatesWithoutReenqueue() {
        var approved = entity(StatusOrcamento.APROVADO);
        when(repository.findByIdForUpdate(4L)).thenReturn(Optional.of(approved));
        approved.setId(4L);
        assertEquals(StatusOrcamento.APROVADO, service.aprovar(4L, "Ana", null).getStatus());

        var rejected = entity(StatusOrcamento.REPROVADO);
        when(repository.findByIdForUpdate(5L)).thenReturn(Optional.of(rejected));
        rejected.setId(5L);
        assertEquals(StatusOrcamento.REPROVADO, service.recusar(5L, "Motivo", "Ana", null).getStatus());
        verify(outbox, never()).save(any());
    }

    @Test
    void recusaAcceptsNullReasonAndBlankSignatureAndRejectsNotFound() {
        var entity = entity(StatusOrcamento.DISPONIVEL);
        when(repository.findByIdForUpdate(6L)).thenReturn(Optional.of(entity));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        entity.setId(6L);

        var refused = service.recusar(6L, null, " ", null);
        assertNull(refused.getRecusaMotivo());
        assertNull(refused.getAssinaturaNome());

        when(repository.findByIdForUpdate(7L)).thenReturn(Optional.empty());
        assertThrows(ApplicationException.class,
                () -> service.aprovar(7L, "Ana", null));
        assertThrows(ApplicationException.class,
                () -> service.recusar(7L, "Motivo", "Ana", null));
    }

    @Test
    void tokenRejectsMissingHashAndMissingExpiry() {
        var entity = entity(StatusOrcamento.DISPONIVEL);
        entity.setPublicTokenHash(null);
        entity.setPublicTokenExpiraEm(LocalDateTime.parse("2026-01-02T00:00:00"));
        when(repository.findById(8L)).thenReturn(Optional.of(entity));
        assertThrows(ApplicationException.class, () -> service.buscarPorToken(8L, "secret"));

        entity.setPublicTokenHash("hash");
        entity.setPublicTokenExpiraEm(null);
        assertThrows(ApplicationException.class, () -> service.buscarPorToken(8L, "secret"));

        assertThrows(ApplicationException.class, () -> service.buscarPorToken(8L, null));
    }
}
