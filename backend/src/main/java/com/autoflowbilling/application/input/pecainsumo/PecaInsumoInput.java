package com.autoflowbilling.application.input.pecainsumo;

import com.autoflowbilling.domain.pecainsumo.CategoriaPecaInsumo;

import java.math.BigDecimal;

public record PecaInsumoInput(
        String nome,
        BigDecimal valor,
        int quantidade,
        CategoriaPecaInsumo tipo
) {
}
