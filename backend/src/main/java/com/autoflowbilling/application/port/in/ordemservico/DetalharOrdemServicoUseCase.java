package com.autoflowbilling.application.port.in.ordemservico;

import com.autoflowbilling.application.output.ordemservico.OrdemServicoDetalheOutput;

public interface DetalharOrdemServicoUseCase {
    OrdemServicoDetalheOutput execute(String numeroOs);
}
