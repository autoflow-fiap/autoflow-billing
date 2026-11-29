package com.autoflowbilling.application.usecases.cliente;

import com.autoflowbilling.application.exception.ClienteDuplicadoException;
import com.autoflowbilling.application.gateway.ClienteGateway;
import com.autoflowbilling.application.input.cliente.ClienteInput;
import com.autoflowbilling.application.output.cliente.ClienteOutput;
import com.autoflowbilling.application.port.in.cliente.CriarClienteUseCase;
import com.autoflowbilling.domain.cliente.Cliente;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class CriarClienteUseCaseImpl implements CriarClienteUseCase {

    private final ClienteGateway clienteGateway;

    @Override
    public ClienteOutput execute(ClienteInput input) {
        Cliente.criar(input.nome(), input.cpfCnpj(), input.telefone(), input.email());
        if (clienteGateway.existsByCpfCnpj(input.cpfCnpj())) {
            throw new ClienteDuplicadoException("CPF/CNPJ já cadastrado");
        }

        return clienteGateway.save(input);
    }
}
