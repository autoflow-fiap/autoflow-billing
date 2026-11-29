package com.autoflowbilling.presentation.ordemservico;

import com.autoflowbilling.domain.ordemservico.ItemNecessario;
import com.autoflowbilling.presentation.ordemservico.request.ItensNecessariosRequest;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-28T22:45:42-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 22.0.2 (Oracle Corporation)"
)
@Component
public class ItensNecessariosControllerMapperImpl implements ItensNecessariosControllerMapper {

    @Override
    public ItemNecessario mapToEntity(ItensNecessariosRequest request) {
        if ( request == null ) {
            return null;
        }

        ItemNecessario itemNecessario = new ItemNecessario();

        itemNecessario.setPecaInsumoId( request.pecaInsumoId() );
        itemNecessario.setQuantidade( request.quantidade() );

        return itemNecessario;
    }

    @Override
    public List<ItemNecessario> mapToEntities(List<ItensNecessariosRequest> requests) {
        if ( requests == null ) {
            return null;
        }

        List<ItemNecessario> list = new ArrayList<ItemNecessario>( requests.size() );
        for ( ItensNecessariosRequest itensNecessariosRequest : requests ) {
            list.add( mapToEntity( itensNecessariosRequest ) );
        }

        return list;
    }
}
