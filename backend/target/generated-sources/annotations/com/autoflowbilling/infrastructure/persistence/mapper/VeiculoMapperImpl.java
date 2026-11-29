package com.autoflowbilling.infrastructure.persistence.mapper;

import com.autoflowbilling.application.input.veiculo.CadastrarVeiculoCommand;
import com.autoflowbilling.application.input.veiculo.VeiculoInput;
import com.autoflowbilling.application.output.veiculo.VeiculoClienteOutput;
import com.autoflowbilling.application.output.veiculo.VeiculoOutput;
import com.autoflowbilling.infrastructure.persistence.entity.cliente.ClienteEntity;
import com.autoflowbilling.infrastructure.persistence.entity.veiculo.VeiculoEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-29T19:58:10-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.11 (Oracle Corporation)"
)
@Component
public class VeiculoMapperImpl implements VeiculoMapper {

    @Override
    public VeiculoEntity mapToEntity(CadastrarVeiculoCommand request, ClienteEntity cliente) {
        if ( request == null && cliente == null ) {
            return null;
        }

        VeiculoEntity veiculoEntity = new VeiculoEntity();

        if ( request != null ) {
            veiculoEntity.setMarca( request.marca() );
            veiculoEntity.setAno( request.ano() );
            veiculoEntity.setPlaca( request.placa() );
            veiculoEntity.setModelo( request.modelo() );
        }
        veiculoEntity.setCliente( cliente );

        return veiculoEntity;
    }

    @Override
    public void updateEntity(VeiculoInput request, VeiculoEntity veiculoEntity) {
        if ( request == null ) {
            return;
        }

        veiculoEntity.setMarca( request.marca() );
        veiculoEntity.setAno( request.ano() );
        veiculoEntity.setPlaca( request.placa() );
        veiculoEntity.setModelo( request.modelo() );
    }

    @Override
    public VeiculoOutput mapToOutput(VeiculoEntity veiculoEntity) {
        if ( veiculoEntity == null ) {
            return null;
        }

        Long clienteId = null;
        VeiculoClienteOutput cliente = null;
        Long id = null;
        String placa = null;
        String marca = null;
        String modelo = null;
        Integer ano = null;

        clienteId = veiculoEntityClienteId( veiculoEntity );
        cliente = mapToClienteOutput( veiculoEntity.getCliente() );
        id = veiculoEntity.getId();
        placa = veiculoEntity.getPlaca();
        marca = veiculoEntity.getMarca();
        modelo = veiculoEntity.getModelo();
        ano = veiculoEntity.getAno();

        VeiculoOutput veiculoOutput = new VeiculoOutput( id, placa, marca, modelo, ano, clienteId, cliente );

        return veiculoOutput;
    }

    @Override
    public VeiculoClienteOutput mapToClienteOutput(ClienteEntity clienteEntity) {
        if ( clienteEntity == null ) {
            return null;
        }

        Long id = null;
        String nome = null;
        String cpfCnpj = null;
        String telefone = null;
        String email = null;

        id = clienteEntity.getId();
        nome = clienteEntity.getNome();
        cpfCnpj = clienteEntity.getCpfCnpj();
        telefone = clienteEntity.getTelefone();
        email = clienteEntity.getEmail();

        VeiculoClienteOutput veiculoClienteOutput = new VeiculoClienteOutput( id, nome, cpfCnpj, telefone, email );

        return veiculoClienteOutput;
    }

    private Long veiculoEntityClienteId(VeiculoEntity veiculoEntity) {
        ClienteEntity cliente = veiculoEntity.getCliente();
        if ( cliente == null ) {
            return null;
        }
        return cliente.getId();
    }
}
