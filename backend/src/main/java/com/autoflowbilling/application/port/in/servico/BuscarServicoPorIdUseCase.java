package com.autoflowbilling.application.port.in.servico;

import com.autoflowbilling.application.output.servico.ServicoOutput;

public interface BuscarServicoPorIdUseCase {
    ServicoOutput execute(Long id);
}
