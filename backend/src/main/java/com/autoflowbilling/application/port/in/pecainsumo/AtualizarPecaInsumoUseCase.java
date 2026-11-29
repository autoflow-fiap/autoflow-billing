package com.autoflowbilling.application.port.in.pecainsumo;

import com.autoflowbilling.application.input.pecainsumo.PecaInsumoInput;
import com.autoflowbilling.application.output.pecainsumo.PecaInsumoOutput;

public interface AtualizarPecaInsumoUseCase {
    PecaInsumoOutput execute(Long id, PecaInsumoInput request);
}
