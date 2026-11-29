package com.autoflowbilling.presentation.veiculo;

import com.autoflowbilling.application.input.veiculo.CadastrarVeiculoCommand;
import com.autoflowbilling.application.input.veiculo.VeiculoInput;
import com.autoflowbilling.application.output.veiculo.VeiculoClienteOutput;
import com.autoflowbilling.application.output.veiculo.VeiculoOutput;
import com.autoflowbilling.presentation.cliente.response.ClienteVeiculoResponse;
import com.autoflowbilling.presentation.veiculo.request.VeiculoRequest;
import com.autoflowbilling.presentation.veiculo.request.VeiculoUpdateRequest;
import com.autoflowbilling.presentation.veiculo.response.VeiculoResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface VeiculoControllerMapper {

    CadastrarVeiculoCommand toInput(VeiculoRequest request);

    VeiculoInput toInput(VeiculoUpdateRequest request);

    VeiculoResponse toResponse(VeiculoOutput output);

    ClienteVeiculoResponse toResponse(VeiculoClienteOutput output);
}
