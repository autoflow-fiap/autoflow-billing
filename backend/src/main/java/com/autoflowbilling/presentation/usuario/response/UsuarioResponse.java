package com.autoflowbilling.presentation.usuario.response;

import com.autoflowbilling.domain.usuario.RoleEnum;


public record UsuarioResponse(Long id,
                              String nome,
                              String email,
                              RoleEnum role) {
}
