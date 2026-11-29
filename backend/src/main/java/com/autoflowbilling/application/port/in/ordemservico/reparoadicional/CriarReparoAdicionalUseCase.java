package com.autoflowbilling.application.port.in.ordemservico.reparoadicional;

import com.autoflowbilling.application.input.ordemservico.reparoadicional.CriarReparoAdicionalCommand;
import com.autoflowbilling.application.output.ordemservico.reparoadicional.CriarReparoAdicionalOutput;

public interface CriarReparoAdicionalUseCase {
    CriarReparoAdicionalOutput execute(CriarReparoAdicionalCommand command);
}
