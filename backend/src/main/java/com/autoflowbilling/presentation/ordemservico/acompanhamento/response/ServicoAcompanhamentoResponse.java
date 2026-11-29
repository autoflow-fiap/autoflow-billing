package com.autoflowbilling.presentation.ordemservico.acompanhamento.response;

import com.autoflowbilling.domain.ordemservico.StatusServicoOs;

import java.math.BigDecimal;

public record ServicoAcompanhamentoResponse(
        Long id,
        String nome,
        BigDecimal valor,
        StatusServicoOs status
) {
}