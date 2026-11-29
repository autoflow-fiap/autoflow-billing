package com.autoflowbilling.application.port.in.usuario;

import com.autoflowbilling.application.input.usuario.LoginInput;
import com.autoflowbilling.application.output.usuario.LoginOutput;

public interface LoginUsuarioUseCase {
    LoginOutput execute(LoginInput input);
}
