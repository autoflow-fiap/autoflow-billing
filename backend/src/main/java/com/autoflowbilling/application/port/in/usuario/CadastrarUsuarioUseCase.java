package com.autoflowbilling.application.port.in.usuario;

import com.autoflowbilling.application.input.usuario.RegistroInput;
import com.autoflowbilling.application.output.usuario.UsuarioOutput;

public interface CadastrarUsuarioUseCase {
    UsuarioOutput execute(RegistroInput request);
}
