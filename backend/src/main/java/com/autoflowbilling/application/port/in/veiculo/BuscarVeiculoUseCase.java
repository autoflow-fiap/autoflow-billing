package com.autoflowbilling.application.port.in.veiculo;

import com.autoflowbilling.application.output.veiculo.VeiculoOutput;

public interface BuscarVeiculoUseCase {
    VeiculoOutput execute(Long id);
}
