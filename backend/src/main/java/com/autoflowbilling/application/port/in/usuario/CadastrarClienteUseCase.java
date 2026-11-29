package com.autoflowbilling.application.port.in.usuario;

import com.autoflowbilling.application.input.usuario.RegistroInput;
import com.autoflowbilling.application.output.cliente.ClienteOutput;
import com.autoflowbilling.domain.usuario.Usuario;

public interface CadastrarClienteUseCase {
    ClienteOutput execute(RegistroInput request, Usuario usuario);
}
