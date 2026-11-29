package com.autoflowbilling.presentation.ordemservico;

import com.autoflowbilling.domain.ordemservico.ServicoSolicitado;
import com.autoflowbilling.presentation.ordemservico.request.ServicoSolicitadoRequest;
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
public class ServicoSolicitadoControllerMapperImpl implements ServicoSolicitadoControllerMapper {

    @Override
    public ServicoSolicitado mapToEntity(ServicoSolicitadoRequest servicoSolicitadoRequest) {
        if ( servicoSolicitadoRequest == null ) {
            return null;
        }

        ServicoSolicitado servicoSolicitado = new ServicoSolicitado();

        servicoSolicitado.setServicoId( servicoSolicitadoRequest.servicoId() );

        return servicoSolicitado;
    }

    @Override
    public List<ServicoSolicitado> mapToEntities(List<ServicoSolicitadoRequest> servicosRequest) {
        if ( servicosRequest == null ) {
            return null;
        }

        List<ServicoSolicitado> list = new ArrayList<ServicoSolicitado>( servicosRequest.size() );
        for ( ServicoSolicitadoRequest servicoSolicitadoRequest : servicosRequest ) {
            list.add( mapToEntity( servicoSolicitadoRequest ) );
        }

        return list;
    }
}
