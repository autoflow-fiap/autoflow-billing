package com.autoflowbilling.presentation.orcamento.response;

import com.autoflowbilling.domain.orcamento.OrcamentoServico;

import java.math.BigDecimal;

public record OrcamentoServicoResponse(
        Long servicoId,
        String nome,
        BigDecimal quantidade,
        BigDecimal valorUnitario,
        String moeda,
        BigDecimal valor
) {
    public static OrcamentoServicoResponse from(OrcamentoServico servico) {
        return new OrcamentoServicoResponse(
                servico.getServicoId(),
                servico.getNome(),
                servico.getQuantidade(),
                servico.getValorUnitario(),
                servico.getMoeda(),
                servico.getValor()
        );
    }
}
