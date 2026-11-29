package com.autoflowbilling.application.port.in.ordemservico.reparoadicional;

import com.autoflowbilling.domain.ordemservico.OrdemServico;

public interface AprovarReparoAdicionalUseCase {
    OrdemServico execute(Long reparoAdicionalId);
}
