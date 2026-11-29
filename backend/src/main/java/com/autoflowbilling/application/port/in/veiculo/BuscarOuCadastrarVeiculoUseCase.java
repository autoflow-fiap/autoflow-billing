package com.autoflowbilling.application.port.in.veiculo;

import com.autoflowbilling.application.input.veiculo.VeiculoInput;
import com.autoflowbilling.application.output.veiculo.VeiculoOutput;

public interface BuscarOuCadastrarVeiculoUseCase {
    VeiculoOutput execute(Long clienteId, VeiculoInput input);
}
