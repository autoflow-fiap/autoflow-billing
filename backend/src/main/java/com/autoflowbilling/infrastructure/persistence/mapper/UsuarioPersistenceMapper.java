package com.autoflowbilling.infrastructure.persistence.mapper;

import com.autoflowbilling.domain.usuario.Usuario;
import com.autoflowbilling.infrastructure.persistence.entity.usuario.UsuarioEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UsuarioPersistenceMapper {

    Usuario toDomain(UsuarioEntity entity);

    UsuarioEntity toEntity(Usuario usuario);
}
