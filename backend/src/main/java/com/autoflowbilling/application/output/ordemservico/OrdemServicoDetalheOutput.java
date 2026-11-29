package com.autoflowbilling.application.output.ordemservico;

import com.autoflowbilling.domain.orcamento.Orcamento;
import com.autoflowbilling.domain.ordemservico.OrdemServico;

public record OrdemServicoDetalheOutput(
        OrdemServico ordemServico,
        Orcamento orcamentoAtual
) {
}
