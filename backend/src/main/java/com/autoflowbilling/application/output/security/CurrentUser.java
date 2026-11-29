package com.autoflowbilling.application.output.security;

import com.autoflowbilling.domain.usuario.RoleEnum;

public record CurrentUser(String email, RoleEnum role) {

    public boolean hasRole(RoleEnum expectedRole) {
        return expectedRole.equals(role);
    }
}
