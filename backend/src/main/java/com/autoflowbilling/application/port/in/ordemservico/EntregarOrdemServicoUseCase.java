package com.autoflowbilling.application.port.in.ordemservico;

import com.autoflowbilling.domain.ordemservico.OrdemServico;

public interface EntregarOrdemServicoUseCase {
    OrdemServico execute(String numeroOs);
}
