package com.autoflowbilling.application.input.usuario;

import com.autoflowbilling.domain.usuario.RoleEnum;

public record RegistroInput(
        String nome,
        String email,
        String cpfCnpj,
        String telefone,
        String senha,
        RoleEnum role
) {

    public RegistroInput {
        if (role == null) {
            role = RoleEnum.CLIENTE;
        }
    }
}
