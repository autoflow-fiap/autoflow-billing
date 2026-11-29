package com.autoflowbilling.domain.ordemservico;

public record SituacaoEstoque(
        Integer quantidadeDisponivel,
        MotivoPendenciaItem motivoPendencia
) {
}