package com.autoflowbilling.infrastructure.persistence.mapper;

import com.autoflowbilling.domain.orcamento.*;
import com.autoflowbilling.domain.pecainsumo.CategoriaPecaInsumo;
import com.autoflowbilling.infrastructure.persistence.entity.orcamento.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrcamentoPersistenceMapperTest {
    private final OrcamentoPersistenceMapper mapper = new OrcamentoPersistenceMapper();

    @Test
    void mapsAllDomainAndPersistenceNestedObjects() {
        var cliente = new ClienteOrcamentoSnapshotPersistenceEntity();
        cliente.setNome("Ana");
        cliente.setCpfCnpj("123");
        cliente.setEmail("ana@test");
        cliente.setTelefone("111");
        var veiculo = new VeiculoOrcamentoSnapshotPersistenceEntity();
        veiculo.setPlaca("ABC1D23");
        veiculo.setMarca("Fiat");
        veiculo.setModelo("Uno");
        veiculo.setAno(2020);
        var servico = new OrcamentoServicoPersistenceEntity();
        servico.setServicoId(5L);
        servico.setNome("Troca");
        servico.setValor(BigDecimal.TEN);
        servico.setQuantidade(new BigDecimal("2.5"));
        servico.setValorUnitario(new BigDecimal("4.00"));
        servico.setMoeda("BRL");
        var item = new OrcamentoItemNecessarioPersistenceEntity();
        item.setPecaInsumoId(7L);
        item.setServicoOsId(8L);
        item.setNome("Filtro");
        item.setTipo(CategoriaPecaInsumo.PECA);
        item.setValorUnitario(BigDecimal.ONE);
        item.setQuantidade(2);
        item.setValorTotal(BigDecimal.valueOf(2));

        var entity = OrcamentoPersistenceEntity.builder()
                .id(1L).ordemServicoId(10L).tipo(TipoOrcamento.PRINCIPAL).versao(1)
                .status(StatusOrcamento.DISPONIVEL).totalServicos(BigDecimal.TEN)
                .osId(UUID.randomUUID()).idOrcamento(UUID.randomUUID()).filialId(UUID.randomUUID())
                .referenciaOrigemTipo("DIAGNOSIS").referenciaOrigemId(UUID.randomUUID())
                .referenciaOrigemRevisao(3).moeda("BRL")
                .totalItens(BigDecimal.valueOf(2)).totalGeral(BigDecimal.valueOf(12))
                .cliente(cliente).veiculo(veiculo).servicos(List.of(servico)).itens(List.of(item))
                .build();

        var domain = mapper.toDomain(entity);
        assertEquals("Ana", domain.getCliente().getNome());
        assertEquals("ABC1D23", domain.getVeiculo().getPlaca());
        assertEquals("Troca", domain.getServicos().getFirst().getNome());
        assertEquals(new BigDecimal("2.5"), domain.getServicos().getFirst().getQuantidade());
        assertEquals(new BigDecimal("4.00"), domain.getServicos().getFirst().getValorUnitario());
        assertEquals("BRL", domain.getServicos().getFirst().getMoeda());
        assertNotNull(domain.getReferenciaIntegracao());
        assertEquals(entity.getFilialId(), domain.getReferenciaIntegracao().filialId());
        assertEquals(entity.getReferenciaOrigemId(), domain.getReferenciaIntegracao().origemId());
        assertEquals(3, domain.getReferenciaIntegracao().revisaoOrigem());
        assertEquals("Filtro", domain.getItens().getFirst().getNome());

        var mappedBack = mapper.toEntity(domain);
        assertEquals(1L, mappedBack.getId());
        assertEquals("Ana", mappedBack.getCliente().getNome());
        assertEquals("Filtro", mappedBack.getItens().getFirst().getNome());
        assertEquals(entity.getFilialId(), mappedBack.getFilialId());
        assertEquals(entity.getReferenciaOrigemId(), mappedBack.getReferenciaOrigemId());
        assertEquals(new BigDecimal("2.5"), mappedBack.getServicos().getFirst().getQuantidade());
        assertEquals(new BigDecimal("4.00"), mappedBack.getServicos().getFirst().getValorUnitario());
    }

    @Test
    void handlesNullCollectionsAndSnapshots() {
        var entity = new OrcamentoPersistenceEntity();
        var cliente = new ClienteOrcamentoSnapshotPersistenceEntity();
        var veiculo = new VeiculoOrcamentoSnapshotPersistenceEntity();
        entity.setCliente(cliente);
        entity.setVeiculo(veiculo);
        var domain = mapper.toDomain(entity);
        assertNotNull(domain.getCliente());
        assertNotNull(domain.getVeiculo());
        assertNull(domain.getServicos());
        assertNull(domain.getItens());

        var mappedBack = mapper.toEntity(domain);
        assertNotNull(mappedBack.getCliente());
        assertNotNull(mappedBack.getVeiculo());
    }
}
