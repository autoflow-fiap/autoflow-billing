package com.autoflowbilling.application.port.in.usuario;

import com.autoflowbilling.domain.usuario.Usuario;

public interface BuscarMecanicoPorIdUseCase {
    Usuario execute(Long mecanicoId);
}
