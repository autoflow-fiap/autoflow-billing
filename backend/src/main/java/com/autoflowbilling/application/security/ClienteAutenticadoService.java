package com.autoflowbilling.application.security;

import com.autoflowbilling.application.exception.ClienteAutenticadoNaoEncontradoException;
import com.autoflowbilling.application.exception.UsuarioNaoAutenticadoException;
import com.autoflowbilling.application.gateway.CurrentUserGateway;
import com.autoflowbilling.application.gateway.VeiculoClienteGateway;
import com.autoflowbilling.application.output.security.CurrentUser;
import com.autoflowbilling.domain.usuario.RoleEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClienteAutenticadoService {

    private final CurrentUserGateway currentUserGateway;
    private final VeiculoClienteGateway clienteGateway;

    public Optional<Long> getClienteId() {
        CurrentUser currentUser = currentUserGateway.getCurrentUser()
                .orElseThrow(() -> new UsuarioNaoAutenticadoException(
                        "Usuário não autenticado"));

        if (!currentUser.hasRole(RoleEnum.CLIENTE)) {
            return Optional.empty();
        }

        Long clienteId = clienteGateway.findIdByUsuarioEmail(currentUser.email())
                .orElseThrow(() -> new ClienteAutenticadoNaoEncontradoException(
                        "Cliente não encontrado para o usuário autenticado"));

        return Optional.of(clienteId);
    }
}
