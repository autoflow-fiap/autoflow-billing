package com.autoflowbilling.application.output.pecainsumo;

import com.autoflowbilling.domain.pecainsumo.CategoriaPecaInsumo;

import java.math.BigDecimal;

public record PecaInsumoOutput(
        Long id,
        String nome,
        BigDecimal valor,
        int quantidade,
        CategoriaPecaInsumo tipo) {
}
