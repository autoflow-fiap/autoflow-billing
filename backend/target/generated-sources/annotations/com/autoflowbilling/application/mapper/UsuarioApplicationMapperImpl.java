package com.autoflowbilling.application.mapper;

import com.autoflowbilling.application.output.usuario.UsuarioOutput;
import com.autoflowbilling.domain.usuario.Usuario;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-29T19:58:10-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.11 (Oracle Corporation)"
)
public class UsuarioApplicationMapperImpl implements UsuarioApplicationMapper {

    @Override
    public List<UsuarioOutput> toOutput(List<Usuario> usuarios) {
        if ( usuarios == null ) {
            return null;
        }

        List<UsuarioOutput> list = new ArrayList<UsuarioOutput>( usuarios.size() );
        for ( Usuario usuario : usuarios ) {
            list.add( toOutput( usuario ) );
        }

        return list;
    }

    @Override
    public UsuarioOutput toOutput(Usuario usuario) {
        if ( usuario == null ) {
            return null;
        }

        UsuarioOutput.UsuarioOutputBuilder usuarioOutput = UsuarioOutput.builder();

        usuarioOutput.id( usuario.getId() );
        usuarioOutput.nome( usuario.getNome() );
        usuarioOutput.email( usuario.getEmail() );
        usuarioOutput.cpfCnpj( usuario.getCpfCnpj() );
        usuarioOutput.role( usuario.getRole() );

        return usuarioOutput.build();
    }
}
