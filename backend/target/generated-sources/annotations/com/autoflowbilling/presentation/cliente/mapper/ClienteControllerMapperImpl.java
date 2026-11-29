package com.autoflowbilling.presentation.cliente.mapper;

import com.autoflowbilling.application.input.cliente.ClienteInput;
import com.autoflowbilling.application.input.cliente.ClienteStatusInput;
import com.autoflowbilling.application.output.cliente.ClienteOutput;
import com.autoflowbilling.application.output.cliente.ClienteVeiculoOutput;
import com.autoflowbilling.domain.cliente.ClienteStatus;
import com.autoflowbilling.presentation.cliente.request.ClienteRequest;
import com.autoflowbilling.presentation.cliente.request.ClienteStatusRequest;
import com.autoflowbilling.presentation.cliente.response.ClienteResponse;
import com.autoflowbilling.presentation.veiculo.response.VeiculoClienteResponse;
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
public class ClienteControllerMapperImpl implements ClienteControllerMapper {

    @Override
    public ClienteInput toInput(ClienteRequest request) {
        if ( request == null ) {
            return null;
        }

        String nome = null;
        String cpfCnpj = null;
        String telefone = null;
        String email = null;

        nome = request.nome();
        cpfCnpj = request.cpfCnpj();
        telefone = request.telefone();
        email = request.email();

        Long usuarioId = null;
        ClienteStatus status = com.autoflowbilling.domain.cliente.ClienteStatus.ATIVO;

        ClienteInput clienteInput = new ClienteInput( nome, cpfCnpj, telefone, email, usuarioId, status );

        return clienteInput;
    }

    @Override
    public ClienteStatusInput toStatusInput(ClienteStatusRequest request) {
        if ( request == null ) {
            return null;
        }

        ClienteStatus status = null;

        status = request.status();

        ClienteStatusInput clienteStatusInput = new ClienteStatusInput( status );

        return clienteStatusInput;
    }

    @Override
    public ClienteResponse toResponse(ClienteOutput output) {
        if ( output == null ) {
            return null;
        }

        Long id = null;
        String nome = null;
        String cpfCnpj = null;
        String telefone = null;
        String email = null;
        ClienteStatus status = null;
        List<VeiculoClienteResponse> veiculos = null;

        id = output.id();
        nome = output.nome();
        cpfCnpj = output.cpfCnpj();
        telefone = output.telefone();
        email = output.email();
        status = output.status();
        veiculos = clienteVeiculoOutputListToVeiculoClienteResponseList( output.veiculos() );

        ClienteResponse clienteResponse = new ClienteResponse( id, nome, cpfCnpj, telefone, email, status, veiculos );

        return clienteResponse;
    }

    @Override
    public VeiculoClienteResponse toResponse(ClienteVeiculoOutput output) {
        if ( output == null ) {
            return null;
        }

        Long id = null;
        String marca = null;
        Long ano = null;
        String placa = null;
        String modelo = null;

        id = output.id();
        marca = output.marca();
        ano = output.ano();
        placa = output.placa();
        modelo = output.modelo();

        VeiculoClienteResponse veiculoClienteResponse = new VeiculoClienteResponse( id, marca, ano, placa, modelo );

        return veiculoClienteResponse;
    }

    protected List<VeiculoClienteResponse> clienteVeiculoOutputListToVeiculoClienteResponseList(List<ClienteVeiculoOutput> list) {
        if ( list == null ) {
            return null;
        }

        List<VeiculoClienteResponse> list1 = new ArrayList<VeiculoClienteResponse>( list.size() );
        for ( ClienteVeiculoOutput clienteVeiculoOutput : list ) {
            list1.add( toResponse( clienteVeiculoOutput ) );
        }

        return list1;
    }
}
