package com.autoflowbilling.presentation.usuario;

import com.autoflowbilling.application.input.usuario.RegistroInput;
import com.autoflowbilling.application.output.usuario.UsuarioOutput;
import com.autoflowbilling.presentation.usuario.request.RegistroRequest;
import com.autoflowbilling.presentation.usuario.response.UsuarioCadastroResponse;
import com.autoflowbilling.presentation.usuario.response.UsuarioResponse;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UsuarioControllerMapper {
    RegistroInput toInput(RegistroRequest request);

    UsuarioResponse toResponse(UsuarioOutput output);

    List<UsuarioResponse> toResponse(List<UsuarioOutput> outputs);

    UsuarioCadastroResponse toCadastroResponse(UsuarioOutput output);
}
