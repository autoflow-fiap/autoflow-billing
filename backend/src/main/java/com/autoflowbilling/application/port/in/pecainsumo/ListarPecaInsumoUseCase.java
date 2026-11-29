package com.autoflowbilling.application.port.in.pecainsumo;

import com.autoflowbilling.application.output.pecainsumo.PecaInsumoOutput;

import java.util.List;

public interface ListarPecaInsumoUseCase {
    List<PecaInsumoOutput> execute();
}
