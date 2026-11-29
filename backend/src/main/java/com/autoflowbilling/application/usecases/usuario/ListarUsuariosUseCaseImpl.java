package com.autoflowbilling.application.usecases.usuario;

import com.autoflowbilling.application.gateway.UsuarioGateway;
import com.autoflowbilling.application.mapper.UsuarioApplicationMapper;
import com.autoflowbilling.application.output.usuario.UsuarioOutput;
import com.autoflowbilling.application.port.in.usuario.ListarUsuariosUseCase;
import lombok.RequiredArgsConstructor;

import java.util.List;


@RequiredArgsConstructor
public class ListarUsuariosUseCaseImpl implements ListarUsuariosUseCase {

    private final UsuarioGateway usuarioGateway;
    private final UsuarioApplicationMapper usuarioMapper;

    @Override
    public List<UsuarioOutput> execute() {

        return usuarioMapper.toOutput(
                usuarioGateway.findAll()
        );
    }
}
