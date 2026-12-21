package com.autoflowbilling.infrastructure.orcamento;

import com.autoflowbilling.domain.orcamento.*;
import com.autoflowbilling.domain.pecainsumo.CategoriaPecaInsumo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrcamentoDocumentoAdapterTest {
    private final OrcamentoDocumentoAdapter adapter = new OrcamentoDocumentoAdapter();

    @Test
    void generatesComplementaryPdfWithServicesAndItems() {
        var orcamento = Orcamento.builder()
                .id(1L).ordemServicoId(10L).numeroOs("OS-10").tipo(TipoOrcamento.COMPLEMENTAR)
                .versao(2).status(StatusOrcamento.DISPONIVEL)
                .criadoEm(LocalDateTime.parse("2026-01-01T10:30:00"))
                .totalServicos(new BigDecimal("100.00")).totalItens(new BigDecimal("20.00"))
                .totalGeral(new BigDecimal("120.00"))
                .cliente(ClienteOrcamentoSnapshot.builder().nome("Ana").cpfCnpj("12345678900").build())
                .veiculo(VeiculoOrcamentoSnapshot.builder().placa("ABC1D23").marca("Fiat").modelo("Uno").ano(2020).build())
                .servicos(List.of(OrcamentoServico.builder().servicoId(1L).nome("Diagnostico")
                        .valor(new BigDecimal("100.00")).build()))
                .itens(List.of(OrcamentoItemNecessario.builder().pecaInsumoId(2L).servicoOsId(3L)
                        .nome("Filtro").tipo(CategoriaPecaInsumo.PECA).quantidade(2)
                        .valorUnitario(new BigDecimal("10.00")).valorTotal(new BigDecimal("20.00")).build()))
                .build();

        byte[] pdf = adapter.gerarPdf(orcamento);

        assertNotNull(pdf);
        assertTrue(pdf.length > 1000);
        assertEquals('%', (char) pdf[0]);
    }

    @Test
    void generatesPrincipalPdfWithNoListsAndNullTotal() {
        var orcamento = Orcamento.builder()
                .id(2L).ordemServicoId(11L).numeroOs("OS-11").tipo(TipoOrcamento.PRINCIPAL)
                .versao(1).status(StatusOrcamento.APROVADO)
                .cliente(ClienteOrcamentoSnapshot.builder().nome("Beto").cpfCnpj("987").build())
                .veiculo(VeiculoOrcamentoSnapshot.builder().placa("XYZ9A99").marca("VW").modelo("Gol").ano(2018).build())
                .servicos(null).itens(null).totalServicos(null).totalItens(null).totalGeral(null)
                .build();

        byte[] pdf = adapter.gerarPdf(orcamento);

        assertTrue(pdf.length > 500);
    }
}
