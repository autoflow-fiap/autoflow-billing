package com.autoflowbilling.application.mapper;

import com.autoflowbilling.application.output.usuario.UsuarioOutput;
import com.autoflowbilling.domain.usuario.Usuario;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper
public interface UsuarioApplicationMapper {
    List<UsuarioOutput> toOutput(List<Usuario> usuarios);

    UsuarioOutput toOutput(Usuario usuario);
}
