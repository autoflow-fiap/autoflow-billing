package com.autoflowbilling.application.port.in.pecainsumo;

import com.autoflowbilling.application.output.pecainsumo.PecaInsumoOutput;

public interface BuscarPecaInsumoPorIdUseCase {
    PecaInsumoOutput execute(Long id);
}
