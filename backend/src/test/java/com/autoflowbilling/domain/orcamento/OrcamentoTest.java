package com.autoflowbilling.domain.orcamento;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class OrcamentoTest {
    private static Orcamento disponivel() {
        return Orcamento.builder()
                .status(StatusOrcamento.DISPONIVEL)
                .cliente(ClienteOrcamentoSnapshot.builder().nome("Cliente").build())
                .veiculo(VeiculoOrcamentoSnapshot.builder().placa("ABC1D23").build())
                .build();
    }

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

    @Test
    void operacoesRejeitamOrcamentoNaoDisponivel() {
        var aprovado = Orcamento.builder()
                .status(StatusOrcamento.APROVADO)
                .cliente(ClienteOrcamentoSnapshot.builder().build())
                .veiculo(VeiculoOrcamentoSnapshot.builder().build())
                .build();

        assertThrows(IllegalStateException.class,
                () -> aprovado.aprovar("Cliente", LocalDateTime.now()));
        assertThrows(IllegalStateException.class,
                () -> aprovado.recusar("Motivo", "Cliente", LocalDateTime.now()));
        assertThrows(IllegalStateException.class,
                () -> aprovado.publicar("hash", LocalDateTime.now(), LocalDateTime.now()));
    }

    @Test
    void publicarDefineTokenSomenteComDadosValidos() {
        var orcamento = disponivel();
        var expiracao = LocalDateTime.parse("2026-01-02T00:00:00");
        var disponibilidade = LocalDateTime.parse("2026-01-01T00:00:00");

        orcamento.publicar("hash-1", expiracao, disponibilidade);

        assertEquals("hash-1", orcamento.getPublicTokenHash());
        assertEquals(expiracao, orcamento.getPublicTokenExpiraEm());
        assertEquals(disponibilidade, orcamento.getDisponibilizadoEm());

        assertThrows(IllegalArgumentException.class,
                () -> disponivel().publicar(" ", expiracao, disponibilidade));
        assertThrows(NullPointerException.class,
                () -> disponivel().publicar("hash", null, disponibilidade));
        assertThrows(NullPointerException.class,
                () -> disponivel().publicar("hash", expiracao, null));
    }

    @Test
    void clienteAndVeiculoValueObjectsCoverEqualityBranches() {
        var cliente = ClienteOrcamentoSnapshot.builder().nome("Ana").cpfCnpj("123")
                .email("ana@test").telefone("111").build();
        assertEquals(cliente, cliente);
        assertNotEquals(cliente, null);
        assertNotEquals(cliente, "other");
        assertNotEquals(cliente, ClienteOrcamentoSnapshot.builder().nome("Beto").build());
        assertEquals(cliente.hashCode(),
                cliente.hashCode());
        assertTrue(cliente.toString().contains("Ana"));

        var veiculo = VeiculoOrcamentoSnapshot.builder().placa("ABC").marca("Fiat")
                .modelo("Uno").ano(2020).build();
        assertEquals(veiculo, veiculo);
        assertNotEquals(veiculo, null);
        assertNotEquals(veiculo, "other");
        assertNotEquals(veiculo, VeiculoOrcamentoSnapshot.builder().placa("XYZ").build());
        assertEquals(veiculo.hashCode(), veiculo.hashCode());
        assertTrue(veiculo.toString().contains("ABC"));
    }
}
