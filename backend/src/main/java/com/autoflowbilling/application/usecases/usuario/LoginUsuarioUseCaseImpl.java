package com.autoflowbilling.application.usecases.usuario;

import com.autoflowbilling.application.gateway.AuthenticationGateway;
import com.autoflowbilling.application.gateway.TokenGateway;
import com.autoflowbilling.application.gateway.UsuarioGateway;
import com.autoflowbilling.application.input.usuario.LoginInput;
import com.autoflowbilling.application.output.usuario.LoginOutput;
import com.autoflowbilling.application.port.in.usuario.LoginUsuarioUseCase;
import com.autoflowbilling.domain.usuario.Usuario;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class LoginUsuarioUseCaseImpl implements LoginUsuarioUseCase {

    private final AuthenticationGateway authenticationGateway;
    private final UsuarioGateway usuarioGateway;
    private final TokenGateway tokenGateway;

    @Override
    public LoginOutput execute(LoginInput input) {

        authenticationGateway.authenticate(input.cpfCnpj(), input.senha());

        Usuario usuario = usuarioGateway
                .findByCpfCnpj(input.cpfCnpj())
                .orElseThrow();

        return new LoginOutput(tokenGateway.generateToken(
                usuario.getCpfCnpj(),
                usuario.getRole().name()
        ));
    }
}
