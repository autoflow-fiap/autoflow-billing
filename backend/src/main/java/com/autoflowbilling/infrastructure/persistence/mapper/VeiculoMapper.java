package com.autoflowbilling.infrastructure.persistence.mapper;


import com.autoflowbilling.application.input.veiculo.CadastrarVeiculoCommand;
import com.autoflowbilling.application.input.veiculo.VeiculoInput;
import com.autoflowbilling.application.output.veiculo.VeiculoClienteOutput;
import com.autoflowbilling.application.output.veiculo.VeiculoOutput;
import com.autoflowbilling.infrastructure.persistence.entity.cliente.ClienteEntity;
import com.autoflowbilling.infrastructure.persistence.entity.veiculo.VeiculoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface VeiculoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cliente", source = "cliente")
    VeiculoEntity mapToEntity(CadastrarVeiculoCommand request, ClienteEntity cliente);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cliente", ignore = true)
    void updateEntity(VeiculoInput request, @MappingTarget VeiculoEntity veiculoEntity);

    @Mapping(target = "clienteId", source = "cliente.id")
    @Mapping(target = "cliente", source = "cliente")
    VeiculoOutput mapToOutput(VeiculoEntity veiculoEntity);

    VeiculoClienteOutput mapToClienteOutput(ClienteEntity clienteEntity);
}
