package com.autoflowbilling.presentation.veiculo;

import com.autoflowbilling.application.input.veiculo.CadastrarVeiculoCommand;
import com.autoflowbilling.application.input.veiculo.VeiculoInput;
import com.autoflowbilling.application.output.veiculo.VeiculoClienteOutput;
import com.autoflowbilling.application.output.veiculo.VeiculoOutput;
import com.autoflowbilling.presentation.cliente.response.ClienteVeiculoResponse;
import com.autoflowbilling.presentation.veiculo.request.VeiculoRequest;
import com.autoflowbilling.presentation.veiculo.request.VeiculoUpdateRequest;
import com.autoflowbilling.presentation.veiculo.response.VeiculoResponse;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-29T19:58:10-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.11 (Oracle Corporation)"
)
@Component
public class VeiculoControllerMapperImpl implements VeiculoControllerMapper {

    @Override
    public CadastrarVeiculoCommand toInput(VeiculoRequest request) {
        if ( request == null ) {
            return null;
        }

        String cpfCnpj = null;
        String placa = null;
        String marca = null;
        String modelo = null;
        Integer ano = null;

        cpfCnpj = request.cpfCnpj();
        placa = request.placa();
        marca = request.marca();
        modelo = request.modelo();
        ano = request.ano();

        CadastrarVeiculoCommand cadastrarVeiculoCommand = new CadastrarVeiculoCommand( cpfCnpj, placa, marca, modelo, ano );

        return cadastrarVeiculoCommand;
    }

    @Override
    public VeiculoInput toInput(VeiculoUpdateRequest request) {
        if ( request == null ) {
            return null;
        }

        String marca = null;
        Integer ano = null;
        String placa = null;
        String modelo = null;

        marca = request.marca();
        ano = request.ano();
        placa = request.placa();
        modelo = request.modelo();

        VeiculoInput veiculoInput = new VeiculoInput( marca, ano, placa, modelo );

        return veiculoInput;
    }

    @Override
    public VeiculoResponse toResponse(VeiculoOutput output) {
        if ( output == null ) {
            return null;
        }

        Long id = null;
        String marca = null;
        int ano = 0;
        String placa = null;
        String modelo = null;
        ClienteVeiculoResponse cliente = null;

        id = output.id();
        marca = output.marca();
        if ( output.ano() != null ) {
            ano = output.ano();
        }
        placa = output.placa();
        modelo = output.modelo();
        cliente = toResponse( output.cliente() );

        VeiculoResponse veiculoResponse = new VeiculoResponse( id, marca, ano, placa, modelo, cliente );

        return veiculoResponse;
    }

    @Override
    public ClienteVeiculoResponse toResponse(VeiculoClienteOutput output) {
        if ( output == null ) {
            return null;
        }

        Long id = null;
        String nome = null;
        String cpfCnpj = null;
        String telefone = null;
        String email = null;

        id = output.id();
        nome = output.nome();
        cpfCnpj = output.cpfCnpj();
        telefone = output.telefone();
        email = output.email();

        ClienteVeiculoResponse clienteVeiculoResponse = new ClienteVeiculoResponse( id, nome, cpfCnpj, telefone, email );

        return clienteVeiculoResponse;
    }
}
