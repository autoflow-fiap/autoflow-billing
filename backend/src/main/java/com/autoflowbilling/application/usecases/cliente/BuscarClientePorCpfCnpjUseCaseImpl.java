package com.autoflowbilling.application.usecases.cliente;

import com.autoflowbilling.application.exception.ClienteNaoEncontradoException;
import com.autoflowbilling.application.gateway.ClienteGateway;
import com.autoflowbilling.application.output.cliente.ClienteOutput;
import com.autoflowbilling.application.port.in.cliente.BuscarClientePorCpfCnpjUseCase;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class BuscarClientePorCpfCnpjUseCaseImpl implements BuscarClientePorCpfCnpjUseCase {

    private final ClienteGateway clienteGateway;

    @Override
    public ClienteOutput execute(String cpfCnpj) {
        return clienteGateway.findByCpfCnpj(cpfCnpj)
                .orElseThrow(() -> new ClienteNaoEncontradoException(
                        "Cliente não encontrado com o CPF/CNPJ: " + cpfCnpj));
    }
}
