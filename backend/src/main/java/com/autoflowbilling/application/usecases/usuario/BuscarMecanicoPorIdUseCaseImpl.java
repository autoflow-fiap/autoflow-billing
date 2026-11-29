package com.autoflowbilling.application.usecases.usuario;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.gateway.UsuarioGateway;
import com.autoflowbilling.application.port.in.usuario.BuscarMecanicoPorIdUseCase;
import com.autoflowbilling.domain.usuario.RoleEnum;
import com.autoflowbilling.domain.usuario.Usuario;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class BuscarMecanicoPorIdUseCaseImpl implements BuscarMecanicoPorIdUseCase {

    private final UsuarioGateway usuarioGateway;

    @Override
    public Usuario execute(Long mecanicoId) {

        Usuario usuario = usuarioGateway.findById(mecanicoId)
                .orElseThrow(() -> ApplicationException.notFound(
                        "Mecânico não encontrado."));

        if (!RoleEnum.MECANICO.equals(usuario.getRole())) {
            throw ApplicationException.badRequest(
                    "Usuário informado não é um mecânico."
            );
        }

        return usuario;
    }
}
