package com.autoflowbilling.application.input.ordemservico;

import com.autoflowbilling.domain.ordemservico.StatusOrdemServico;

public record OrdemServicoFiltroInput(String cliente, String numeroOs, StatusOrdemServico status) {
}
