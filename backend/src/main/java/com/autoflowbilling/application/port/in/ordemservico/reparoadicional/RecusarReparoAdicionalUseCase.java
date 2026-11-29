package com.autoflowbilling.application.port.in.ordemservico.reparoadicional;

import com.autoflowbilling.domain.ordemservico.reparoadicional.ReparoAdicional;

public interface RecusarReparoAdicionalUseCase {
    ReparoAdicional execute(Long reparoAdicionalId, String motivo);
}
