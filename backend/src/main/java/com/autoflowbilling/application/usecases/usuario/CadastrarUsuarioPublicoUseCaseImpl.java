package com.autoflowbilling.application.usecases.usuario;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.input.usuario.RegistroInput;
import com.autoflowbilling.application.output.usuario.UsuarioOutput;
import com.autoflowbilling.application.port.in.usuario.CadastrarUsuarioPublicoUseCase;
import com.autoflowbilling.application.port.in.usuario.CadastrarUsuarioUseCase;
import com.autoflowbilling.domain.usuario.RoleEnum;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class CadastrarUsuarioPublicoUseCaseImpl implements CadastrarUsuarioPublicoUseCase {

    private final CadastrarUsuarioUseCase cadastrarUsuarioUseCase;

    @Override
    public UsuarioOutput execute(RegistroInput input) {
        if (!RoleEnum.CLIENTE.equals(input.role())) {
            throw ApplicationException.forbidden("Cadastro público permite apenas a role CLIENTE");
        }

        return cadastrarUsuarioUseCase.execute(input);
    }
}
