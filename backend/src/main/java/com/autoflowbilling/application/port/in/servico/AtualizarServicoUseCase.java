package com.autoflowbilling.application.port.in.servico;

import com.autoflowbilling.application.input.servico.ServicoInput;
import com.autoflowbilling.application.output.servico.ServicoOutput;

public interface AtualizarServicoUseCase {
    ServicoOutput execute(Long id, ServicoInput input);
}
