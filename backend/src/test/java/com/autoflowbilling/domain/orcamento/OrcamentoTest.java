package com.autoflowbilling.domain.orcamento;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class OrcamentoTest {
    @Test
    void aprovaSomenteOrcamentoDisponivel() {
        var orcamento = Orcamento.builder()
                .status(StatusOrcamento.DISPONIVEL)
                .cliente(ClienteOrcamentoSnapshot.builder().nome("Cliente").build())
                .veiculo(VeiculoOrcamentoSnapshot.builder().placa("ABC1D23").build())
                .build();

        orcamento.aprovar("Cliente", LocalDateTime.now());

        assertEquals(StatusOrcamento.APROVADO, orcamento.getStatus());
        assertEquals("Cliente", orcamento.getAssinaturaNome());
    }

    @Test
    void recusaSomenteOrcamentoDisponivel() {
        var orcamento = Orcamento.builder()
                .status(StatusOrcamento.DISPONIVEL)
                .cliente(ClienteOrcamentoSnapshot.builder().nome("Cliente").build())
                .veiculo(VeiculoOrcamentoSnapshot.builder().placa("ABC1D23").build())
                .build();

        orcamento.recusar("Preco", "Cliente", LocalDateTime.now());

        assertEquals(StatusOrcamento.REPROVADO, orcamento.getStatus());
        assertEquals("Preco", orcamento.getRecusaMotivo());
    }
}
