package com.autoflowbilling.application.port.in.ordemservico;

import com.autoflowbilling.application.input.ordemservico.CriarOrdemServicoCommand;
import com.autoflowbilling.application.output.ordemservico.OrdemServicoCriadaOutput;

public interface CriarOrdemServicoUseCase {
    OrdemServicoCriadaOutput execute(CriarOrdemServicoCommand command);
}
