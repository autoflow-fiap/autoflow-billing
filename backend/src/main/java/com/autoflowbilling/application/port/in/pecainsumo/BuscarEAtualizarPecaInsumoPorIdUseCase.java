package com.autoflowbilling.application.port.in.pecainsumo;

import com.autoflowbilling.application.output.pecainsumo.PecaInsumoOutput;

public interface BuscarEAtualizarPecaInsumoPorIdUseCase {
    PecaInsumoOutput execute(Long id);
}
