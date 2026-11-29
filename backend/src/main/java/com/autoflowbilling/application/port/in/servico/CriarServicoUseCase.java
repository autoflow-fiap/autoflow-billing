package com.autoflowbilling.application.port.in.servico;

import com.autoflowbilling.application.input.servico.ServicoInput;
import com.autoflowbilling.application.output.servico.ServicoOutput;

public interface CriarServicoUseCase {
    ServicoOutput execute(ServicoInput input);
}
