package com.autoflowbilling.application.usecases.usuario;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.gateway.ClienteGateway;
import com.autoflowbilling.application.input.cliente.ClienteInput;
import com.autoflowbilling.application.input.usuario.RegistroInput;
import com.autoflowbilling.application.output.cliente.ClienteOutput;
import com.autoflowbilling.application.port.in.usuario.CadastrarClienteUseCase;
import com.autoflowbilling.application.transaction.TransactionalUseCase;
import com.autoflowbilling.domain.usuario.Usuario;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class CadastrarClienteUseCaseImpl implements CadastrarClienteUseCase {

    private final ClienteGateway clienteGateway;

    @TransactionalUseCase
    @Override
    public ClienteOutput execute(
            RegistroInput request,
            Usuario usuario) {

        if (clienteGateway.existsByCpfCnpj(request.cpfCnpj())) {
            throw ApplicationException.conflict("CPF/CNPJ já cadastrado");
        }

        ClienteInput input = new ClienteInput(
                request.nome(),
                request.cpfCnpj(),
                request.telefone(),
                request.email(),
                usuario.getId());

        return clienteGateway.save(input);
    }
}
