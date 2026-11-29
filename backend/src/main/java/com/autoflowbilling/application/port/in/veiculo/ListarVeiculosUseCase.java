package com.autoflowbilling.application.port.in.veiculo;

import com.autoflowbilling.application.input.veiculo.PageInput;
import com.autoflowbilling.application.input.veiculo.VeiculoInput;
import com.autoflowbilling.application.output.veiculo.PageOutput;
import com.autoflowbilling.application.output.veiculo.VeiculoOutput;

public interface ListarVeiculosUseCase {
    PageOutput<VeiculoOutput> execute(VeiculoInput filtro, PageInput page);
}
