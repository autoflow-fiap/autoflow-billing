package com.autoflowbilling.application.usecases.usuario;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.gateway.CurrentUserGateway;
import com.autoflowbilling.application.input.usuario.RegistroInput;
import com.autoflowbilling.application.output.security.CurrentUser;
import com.autoflowbilling.application.output.usuario.UsuarioOutput;
import com.autoflowbilling.application.port.in.usuario.CadastrarStaffUseCase;
import com.autoflowbilling.application.port.in.usuario.CadastrarUsuarioUseCase;
import com.autoflowbilling.application.transaction.TransactionalUseCase;
import com.autoflowbilling.domain.usuario.RoleEnum;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class CadastrarStaffUseCaseImpl implements CadastrarStaffUseCase {

    private final CadastrarUsuarioUseCase cadastrarUsuarioUseCase;
    private final CurrentUserGateway currentUserGateway;

    @TransactionalUseCase
    @Override
    public UsuarioOutput execute(RegistroInput request) {
        CurrentUser caller = currentUserGateway.getCurrentUser()
                .orElseThrow(() -> ApplicationException.unauthorized(
                        "Usuário não autenticado"
                ));

        RoleEnum callerRole = caller.role();

        if (RoleEnum.ATENDENTE.equals(callerRole)
                && (RoleEnum.ADMIN.equals(request.role())
                || RoleEnum.MECANICO.equals(request.role()))) {

            throw ApplicationException.forbidden(
                    "Atendente não pode cadastrar usuários com esta função");
        }

        return cadastrarUsuarioUseCase.execute(request);
    }
}
