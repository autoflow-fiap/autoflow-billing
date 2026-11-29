package com.autoflowbilling.presentation.usuario;

import com.autoflowbilling.application.input.usuario.RegistroInput;
import com.autoflowbilling.application.output.usuario.UsuarioOutput;
import com.autoflowbilling.domain.usuario.RoleEnum;
import com.autoflowbilling.presentation.usuario.request.RegistroRequest;
import com.autoflowbilling.presentation.usuario.response.UsuarioCadastroResponse;
import com.autoflowbilling.presentation.usuario.response.UsuarioResponse;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-29T19:58:10-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.11 (Oracle Corporation)"
)
@Component
public class UsuarioControllerMapperImpl implements UsuarioControllerMapper {

    @Override
    public RegistroInput toInput(RegistroRequest request) {
        if ( request == null ) {
            return null;
        }

        String nome = null;
        String email = null;
        String cpfCnpj = null;
        String telefone = null;
        String senha = null;
        RoleEnum role = null;

        nome = request.nome();
        email = request.email();
        cpfCnpj = request.cpfCnpj();
        telefone = request.telefone();
        senha = request.senha();
        role = request.role();

        RegistroInput registroInput = new RegistroInput( nome, email, cpfCnpj, telefone, senha, role );

        return registroInput;
    }

    @Override
    public UsuarioResponse toResponse(UsuarioOutput output) {
        if ( output == null ) {
            return null;
        }

        Long id = null;
        String nome = null;
        String email = null;
        RoleEnum role = null;

        id = output.id();
        nome = output.nome();
        email = output.email();
        role = output.role();

        UsuarioResponse usuarioResponse = new UsuarioResponse( id, nome, email, role );

        return usuarioResponse;
    }

    @Override
    public List<UsuarioResponse> toResponse(List<UsuarioOutput> outputs) {
        if ( outputs == null ) {
            return null;
        }

        List<UsuarioResponse> list = new ArrayList<UsuarioResponse>( outputs.size() );
        for ( UsuarioOutput usuarioOutput : outputs ) {
            list.add( toResponse( usuarioOutput ) );
        }

        return list;
    }

    @Override
    public UsuarioCadastroResponse toCadastroResponse(UsuarioOutput output) {
        if ( output == null ) {
            return null;
        }

        Long id = null;
        String nome = null;
        String email = null;
        RoleEnum role = null;

        id = output.id();
        nome = output.nome();
        email = output.email();
        role = output.role();

        UsuarioCadastroResponse usuarioCadastroResponse = new UsuarioCadastroResponse( id, nome, email, role );

        return usuarioCadastroResponse;
    }
}
