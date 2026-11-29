package com.autoflowbilling.application.gateway;

import com.autoflowbilling.domain.cliente.ClienteStatus;
import com.autoflowbilling.domain.usuario.Usuario;

public interface UserAuthGateway {

    void save(Usuario usuario);

    void save(Usuario usuario, ClienteStatus clienteStatus);

    void save(Usuario usuario, ClienteStatus clienteStatus, String previousCpfCnpj);

    void delete(Usuario usuario);
}
