package com.autoflowbilling.infrastructure.persistence.mapper;

import com.autoflowbilling.application.input.cliente.ClienteInput;
import com.autoflowbilling.application.output.cliente.ClienteOutput;
import com.autoflowbilling.application.output.cliente.ClienteVeiculoOutput;
import com.autoflowbilling.infrastructure.persistence.entity.cliente.ClienteEntity;
import com.autoflowbilling.infrastructure.persistence.entity.veiculo.VeiculoEntity;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-29T19:58:10-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.11 (Oracle Corporation)"
)
@Component
public class ClienteMapperImpl implements ClienteMapper {

    @Override
    public ClienteEntity mapToEntity(ClienteInput request) {
        if ( request == null ) {
            return null;
        }

        ClienteEntity clienteEntity = new ClienteEntity();

        clienteEntity.setNome( request.nome() );
        clienteEntity.setCpfCnpj( request.cpfCnpj() );
        clienteEntity.setTelefone( request.telefone() );
        clienteEntity.setEmail( request.email() );
        clienteEntity.setStatus( request.status() );

        return clienteEntity;
    }

    @Override
    public void updateEntity(ClienteInput request, ClienteEntity entity) {
        if ( request == null ) {
            return;
        }

        entity.setNome( request.nome() );
        entity.setCpfCnpj( request.cpfCnpj() );
        entity.setTelefone( request.telefone() );
        entity.setEmail( request.email() );
    }

    @Override
    public ClienteOutput mapToOutput(ClienteEntity clienteEntity) {
        if ( clienteEntity == null ) {
            return null;
        }

        ClienteOutput.ClienteOutputBuilder clienteOutput = ClienteOutput.builder();

        clienteOutput.id( clienteEntity.getId() );
        clienteOutput.nome( clienteEntity.getNome() );
        clienteOutput.cpfCnpj( clienteEntity.getCpfCnpj() );
        clienteOutput.telefone( clienteEntity.getTelefone() );
        clienteOutput.email( clienteEntity.getEmail() );
        clienteOutput.status( clienteEntity.getStatus() );
        clienteOutput.veiculos( veiculoEntityListToClienteVeiculoOutputList( clienteEntity.getVeiculos() ) );

        return clienteOutput.build();
    }

    @Override
    public List<ClienteOutput> mapToListOutput(List<ClienteEntity> clientes) {
        if ( clientes == null ) {
            return null;
        }

        List<ClienteOutput> list = new ArrayList<ClienteOutput>( clientes.size() );
        for ( ClienteEntity clienteEntity : clientes ) {
            list.add( mapToOutput( clienteEntity ) );
        }

        return list;
    }

    protected ClienteVeiculoOutput veiculoEntityToClienteVeiculoOutput(VeiculoEntity veiculoEntity) {
        if ( veiculoEntity == null ) {
            return null;
        }

        Long id = null;
        String marca = null;
        Long ano = null;
        String placa = null;
        String modelo = null;

        id = veiculoEntity.getId();
        marca = veiculoEntity.getMarca();
        if ( veiculoEntity.getAno() != null ) {
            ano = veiculoEntity.getAno().longValue();
        }
        placa = veiculoEntity.getPlaca();
        modelo = veiculoEntity.getModelo();

        ClienteVeiculoOutput clienteVeiculoOutput = new ClienteVeiculoOutput( id, marca, ano, placa, modelo );

        return clienteVeiculoOutput;
    }

    protected List<ClienteVeiculoOutput> veiculoEntityListToClienteVeiculoOutputList(List<VeiculoEntity> list) {
        if ( list == null ) {
            return null;
        }

        List<ClienteVeiculoOutput> list1 = new ArrayList<ClienteVeiculoOutput>( list.size() );
        for ( VeiculoEntity veiculoEntity : list ) {
            list1.add( veiculoEntityToClienteVeiculoOutput( veiculoEntity ) );
        }

        return list1;
    }
}
