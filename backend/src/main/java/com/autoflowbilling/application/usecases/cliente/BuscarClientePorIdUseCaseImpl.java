package com.autoflowbilling.application.usecases.cliente;

import com.autoflowbilling.application.exception.ClienteNaoEncontradoException;
import com.autoflowbilling.application.gateway.ClienteGateway;
import com.autoflowbilling.application.output.cliente.ClienteOutput;
import com.autoflowbilling.application.port.in.cliente.BuscarClientePorIdUseCase;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class BuscarClientePorIdUseCaseImpl implements BuscarClientePorIdUseCase {

    private final ClienteGateway clienteGateway;

    @Override
    public ClienteOutput execute(Long id) {
        return clienteGateway.findById(id)
                .orElseThrow(() -> new ClienteNaoEncontradoException(
                        "Cliente não encontrado com o ID: " + id));
    }
}
