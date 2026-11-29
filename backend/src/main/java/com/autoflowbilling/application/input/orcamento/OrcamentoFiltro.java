package com.autoflowbilling.application.input.orcamento;

import com.autoflowbilling.domain.orcamento.StatusOrcamento;
import com.autoflowbilling.domain.orcamento.TipoOrcamento;

public record OrcamentoFiltro(
        StatusOrcamento status,
        String numeroOs,
        String placa,
        String clienteEmail,
        String clienteDocumento,
        TipoOrcamento tipo
) {
}
