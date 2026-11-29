package com.autoflowbilling.application.port.in.ordemservico;

import com.autoflowbilling.application.output.ordemservico.StatusOrdemServicoOutput;

public interface ConsultarStatusOrdemServicoUseCase {
    StatusOrdemServicoOutput execute(String numeroOs, String emailUsuarioAutenticado);
}
