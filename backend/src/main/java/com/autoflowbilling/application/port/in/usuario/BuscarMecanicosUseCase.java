package com.autoflowbilling.application.port.in.usuario;

import com.autoflowbilling.application.output.usuario.UsuarioOutput;

import java.util.List;

public interface BuscarMecanicosUseCase {
    List<UsuarioOutput> execute();
}
