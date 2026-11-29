package com.autoflowbilling.application.gateway;

public interface AuthenticationGateway {

    void authenticate(String cpfCnpj, String senha);
}
