package com.autoflowbilling.application.usecases.cliente;

import com.autoflowbilling.application.gateway.ClienteGateway;
import com.autoflowbilling.application.output.cliente.ClienteOutput;
import com.autoflowbilling.application.port.in.cliente.ListarTodosClientesUseCase;
import lombok.RequiredArgsConstructor;

import java.util.List;


@RequiredArgsConstructor
public class ListarTodosClientesUseCaseImpl implements ListarTodosClientesUseCase {

    private final ClienteGateway clienteGateway;

    @Override
    public List<ClienteOutput> execute() {
        return clienteGateway.findAll();
    }
}
