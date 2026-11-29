package com.autoflowbilling.application.port.in.veiculo;

import com.autoflowbilling.application.input.veiculo.CadastrarVeiculoCommand;
import com.autoflowbilling.application.output.veiculo.VeiculoOutput;

public interface CadastrarVeiculoUseCase {
    VeiculoOutput execute(CadastrarVeiculoCommand input);
}
