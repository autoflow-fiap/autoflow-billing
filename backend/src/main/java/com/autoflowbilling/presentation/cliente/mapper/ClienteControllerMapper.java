package com.autoflowbilling.presentation.cliente.mapper;

import com.autoflowbilling.application.input.cliente.ClienteInput;
import com.autoflowbilling.application.input.cliente.ClienteStatusInput;
import com.autoflowbilling.application.output.cliente.ClienteOutput;
import com.autoflowbilling.application.output.cliente.ClienteVeiculoOutput;
import com.autoflowbilling.presentation.cliente.request.ClienteRequest;
import com.autoflowbilling.presentation.cliente.request.ClienteStatusRequest;
import com.autoflowbilling.presentation.cliente.response.ClienteResponse;
import com.autoflowbilling.presentation.veiculo.response.VeiculoClienteResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ClienteControllerMapper {

    @Mapping(target = "usuarioId", ignore = true)
    @Mapping(target = "status", expression = "java(com.autoflowbilling.domain.cliente.ClienteStatus.ATIVO)")
    ClienteInput toInput(ClienteRequest request);

    ClienteStatusInput toStatusInput(ClienteStatusRequest request);

    ClienteResponse toResponse(ClienteOutput output);

    VeiculoClienteResponse toResponse(ClienteVeiculoOutput output);
}
