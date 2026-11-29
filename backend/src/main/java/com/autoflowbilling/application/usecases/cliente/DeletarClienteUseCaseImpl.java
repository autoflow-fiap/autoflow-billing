package com.autoflowbilling.application.usecases.cliente;

import com.autoflowbilling.application.exception.ClienteNaoEncontradoException;
import com.autoflowbilling.application.gateway.ClienteGateway;
import com.autoflowbilling.application.port.in.cliente.DeletarClienteUseCase;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DeletarClienteUseCaseImpl implements DeletarClienteUseCase {

    private final ClienteGateway clienteGateway;

    @Override
    public void execute(Long id) {
        if (!clienteGateway.existsById(id)) {
            throw new ClienteNaoEncontradoException("Cliente não encontrado com o ID: " + id);
        }
        clienteGateway.deleteById(id);
    }
}
