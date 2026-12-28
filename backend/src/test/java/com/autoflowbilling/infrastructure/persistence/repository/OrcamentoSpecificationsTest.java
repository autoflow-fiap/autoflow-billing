package com.autoflowbilling.infrastructure.persistence.repository;

import com.autoflowbilling.application.input.orcamento.OrcamentoFiltro;
import com.autoflowbilling.domain.orcamento.StatusOrcamento;
import com.autoflowbilling.domain.orcamento.TipoOrcamento;
import com.autoflowbilling.infrastructure.persistence.entity.orcamento.OrcamentoPersistenceEntity;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OrcamentoSpecificationsTest {
    @Test
    void buildsSpecificationForEveryFilter() {
        var filtro = new OrcamentoFiltro(StatusOrcamento.DISPONIVEL, "OS-10", "ABC",
                "ana@test", "123", TipoOrcamento.PRINCIPAL);
        Specification<OrcamentoPersistenceEntity> spec =
                OrcamentoSpecifications.comFiltros(filtro);
        assertNotNull(spec);

        var empty = OrcamentoSpecifications.comFiltros(
                new OrcamentoFiltro(null, "", null, " ", null, null));
        assertNotNull(empty);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Test
    void executesPopulatedAndBlankFilterPredicates() {
        Root root = mock(Root.class);
        CriteriaQuery query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Path statusPath = mock(Path.class);
        Path numeroPath = mock(Path.class);
        Path veiculoPath = mock(Path.class);
        Path placaPath = mock(Path.class);
        Path clientePath = mock(Path.class);
        Path emailPath = mock(Path.class);
        Path documentoPath = mock(Path.class);
        Path tipoPath = mock(Path.class);
        Expression lowerExpression = mock(Expression.class);
        when(root.get("status")).thenReturn(statusPath);
        when(root.get("numeroOs")).thenReturn(numeroPath);
        when(root.get("veiculo")).thenReturn(veiculoPath);
        when(veiculoPath.get("placa")).thenReturn(placaPath);
        when(root.get("cliente")).thenReturn(clientePath);
        when(clientePath.get("email")).thenReturn(emailPath);
        when(clientePath.get("cpfCnpj")).thenReturn(documentoPath);
        when(root.get("tipo")).thenReturn(tipoPath);
        when(cb.lower(any(Expression.class))).thenReturn(lowerExpression);
        when(cb.equal(any(Expression.class), any())).thenReturn(mock(jakarta.persistence.criteria.Predicate.class));

        var populated = OrcamentoSpecifications.comFiltros(new OrcamentoFiltro(
                StatusOrcamento.DISPONIVEL, "OS-10", "ABC",
                "ana@test", "123", TipoOrcamento.PRINCIPAL));
        assertDoesNotThrow(() -> populated.toPredicate(root, query, cb));

        var blank = OrcamentoSpecifications.comFiltros(new OrcamentoFiltro(
                null, " ", null, "", "  ", null));
        assertDoesNotThrow(() -> blank.toPredicate(root, query, cb));
    }
}
