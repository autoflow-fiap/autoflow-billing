package com.autoflowbilling.application.usecases.cliente;

import com.autoflowbilling.application.exception.ClienteNaoEncontradoException;
import com.autoflowbilling.application.gateway.ClienteGateway;
import com.autoflowbilling.application.output.cliente.ClienteOutput;
import com.autoflowbilling.application.port.in.cliente.BuscarClientePorEmailUseCase;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class BuscarClientePorEmailUseCaseImpl implements BuscarClientePorEmailUseCase {

    private final ClienteGateway clienteGateway;

    @Override
    public ClienteOutput execute(String email) {
        return clienteGateway.findByUsuarioEmail(email)
                .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente não encontrado"));
    }
}
