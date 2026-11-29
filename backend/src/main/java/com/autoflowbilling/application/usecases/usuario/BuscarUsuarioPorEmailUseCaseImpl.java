package com.autoflowbilling.application.usecases.usuario;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.gateway.UsuarioGateway;
import com.autoflowbilling.application.port.in.usuario.BuscarUsuarioPorEmailUseCase;
import com.autoflowbilling.domain.usuario.Usuario;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class BuscarUsuarioPorEmailUseCaseImpl implements BuscarUsuarioPorEmailUseCase {

    private final UsuarioGateway usuarioGateway;

    @Override
    public Usuario execute(String email) {

        return usuarioGateway.findByEmail(email)
                .orElseThrow(() -> ApplicationException.notFound(
                        "Usuário autenticado não encontrado."));
    }
}
