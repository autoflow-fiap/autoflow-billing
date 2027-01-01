package com.autoflowbilling.presentation;

import com.autoflowbilling.application.gateway.OrcamentoDocumentoGateway;
import com.autoflowbilling.application.service.OrcamentoService;
import com.autoflowbilling.domain.orcamento.*;
import com.autoflowbilling.domain.pecainsumo.CategoriaPecaInsumo;
import com.autoflowbilling.presentation.orcamento.PublicOrcamentoController;
import com.autoflowbilling.presentation.orcamento.OrcamentoController;
import com.autoflowbilling.presentation.billing.BillingController;
import com.autoflowbilling.presentation.billing.PaymentController;
import com.autoflowbilling.application.service.BillingClosureService;
import com.autoflowbilling.application.service.PaymentService;
import com.autoflowbilling.domain.billing.FinancialState;
import com.autoflowbilling.domain.billing.PaymentStatus;
import com.autoflowbilling.presentation.orcamento.response.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ResponseAndControllerTest {
    @Test
    void responseMapsPopulatedAndEmptyCollections() {
        var cliente = ClienteOrcamentoSnapshot.builder().nome("Ana").build();
        var veiculo = VeiculoOrcamentoSnapshot.builder().placa("ABC1D23").build();
        var orcamento = Orcamento.builder().id(1L).ordemServicoId(10L).tipo(TipoOrcamento.PRINCIPAL)
                .status(StatusOrcamento.DISPONIVEL).versao(1).totalGeral(BigDecimal.TEN)
                .cliente(cliente).veiculo(veiculo)
                .servicos(List.of(OrcamentoServico.builder().servicoId(2L).nome("Diagnostico")
                        .quantidade(new BigDecimal("1.5")).valorUnitario(new BigDecimal("8.00"))
                        .moeda("BRL").valor(BigDecimal.TEN).build()))
                .itens(List.of(OrcamentoItemNecessario.builder().pecaInsumoId(3L).servicoOsId(4L)
                        .nome("Filtro").tipo(CategoriaPecaInsumo.PECA).quantidade(1)
                        .valorUnitario(BigDecimal.ONE).valorTotal(BigDecimal.ONE).build()))
                .build();

        var response = OrcamentoResponse.from(orcamento);
        assertEquals(1, response.servicos().size());
        assertEquals(1, response.itens().size());
        assertEquals("Diagnostico", response.servicos().getFirst().nome());
        assertEquals(new BigDecimal("1.5"), response.servicos().getFirst().quantidade());
        assertEquals(new BigDecimal("8.00"), response.servicos().getFirst().valorUnitario());
        assertEquals("BRL", response.servicos().getFirst().moeda());
        assertEquals("Filtro", response.itens().getFirst().nome());

        orcamento.setServicos(null);
        orcamento.setItens(null);
        var empty = OrcamentoResponse.from(orcamento);
        assertTrue(empty.servicos().isEmpty());
        assertTrue(empty.itens().isEmpty());
    }

    @Test
    void publicControllerUsesTokenAndPdfGateway() {
        var service = mock(OrcamentoService.class);
        var gateway = mock(OrcamentoDocumentoGateway.class);
        var orcamento = Orcamento.builder().id(1L).ordemServicoId(10L).tipo(TipoOrcamento.PRINCIPAL)
                .status(StatusOrcamento.DISPONIVEL).versao(1)
                .cliente(ClienteOrcamentoSnapshot.builder().build())
                .veiculo(VeiculoOrcamentoSnapshot.builder().build()).build();
        when(service.buscarPorToken(1L, "token")).thenReturn(orcamento);
        when(service.aprovar(1L, "Ana", "key")).thenReturn(orcamento);
        when(service.recusar(1L, "Motivo", "Ana", "key")).thenReturn(orcamento);
        when(gateway.gerarPdf(orcamento)).thenReturn(new byte[]{37, 80, 68, 70});
        var controller = new PublicOrcamentoController(service, gateway);

        assertNotNull(controller.consultar(1L, "token"));
        assertNotNull(controller.aprovar(1L, "token", "key", new com.autoflowbilling.presentation.orcamento.request.AprovarOrcamentoRequest("Ana")));
        assertNotNull(controller.recusar(1L, "token", "key", new com.autoflowbilling.presentation.orcamento.request.RecusarOrcamentoRequest("Motivo", "Ana")));
        assertArrayEquals(new byte[]{37, 80, 68, 70}, controller.pdf(1L, "token").getBody());
        verify(gateway).gerarPdf(orcamento);
    }

    @Test
    void standardAndBillingControllersCoverStatusBranches() {
        var orcamentoService = mock(OrcamentoService.class);
        var gateway = mock(OrcamentoDocumentoGateway.class);
        var orcamento = Orcamento.builder().id(1L).ordemServicoId(10L)
                .cliente(ClienteOrcamentoSnapshot.builder().build())
                .veiculo(VeiculoOrcamentoSnapshot.builder().build()).build();
        when(orcamentoService.buscar(1L)).thenReturn(orcamento);
        when(orcamentoService.aprovar(eq(1L), any(), any())).thenReturn(orcamento);
        when(orcamentoService.recusar(eq(1L), any(), any(), any())).thenReturn(orcamento);
        when(orcamentoService.listar(any())).thenReturn(List.of());
        when(gateway.gerarPdf(orcamento)).thenReturn(new byte[]{37, 80, 68, 70});
        var controller = new OrcamentoController(orcamentoService, gateway);
        assertTrue(controller.listar(null, null, null, null, null, null).isEmpty());
        assertNotNull(controller.buscar(1L));
        assertNotNull(controller.aprovar(1L, null, null));
        assertNotNull(controller.recusar(1L, null, null));
        assertNotNull(controller.pdf(1L).getBody());

        var closure = mock(BillingClosureService.class);
        when(closure.financialState(10L)).thenReturn(
                new FinancialState(PaymentStatus.PENDENTE, null, null));
        var billing = new BillingController(closure);
        assertEquals("NAO_CRIADO", billing.internalPaymentStatus(10L).getBody().get("status"));

        for (PaymentStatus status : PaymentStatus.values()) {
            when(closure.financialState(10L)).thenReturn(new FinancialState(status, "20", null));
            assertNotNull(billing.financialState(10L));
            assertNotNull(billing.internalPaymentStatus(10L));
        }

        var payment = mock(PaymentService.class);
        var paymentController = new PaymentController(payment);
        when(payment.startAttempt(eq(10L), eq("key"), any())).thenReturn(java.util.Map.of());
        when(payment.reconcile(33L)).thenReturn(java.util.Map.of("attemptId", "33"));
        assertNotNull(paymentController.createAttempt(10L, "key", null));
        assertNotNull(paymentController.reconcile(33L));
    }
}
