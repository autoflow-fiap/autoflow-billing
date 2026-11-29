package com.autoflowbilling.presentation.pecainsumo;

import com.autoflowbilling.application.input.pecainsumo.PecaInsumoInput;
import com.autoflowbilling.application.output.pecainsumo.PecaInsumoOutput;
import com.autoflowbilling.domain.pecainsumo.CategoriaPecaInsumo;
import com.autoflowbilling.presentation.pecainsumo.request.PecaInsumoRequest;
import com.autoflowbilling.presentation.pecainsumo.response.PecaInsumoResponse;
import java.math.BigDecimal;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-29T19:58:10-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.11 (Oracle Corporation)"
)
@Component
public class PecaInsumoControllerMapperImpl implements PecaInsumoControllerMapper {

    @Override
    public PecaInsumoInput toInput(PecaInsumoRequest request) {
        if ( request == null ) {
            return null;
        }

        String nome = null;
        BigDecimal valor = null;
        int quantidade = 0;
        CategoriaPecaInsumo tipo = null;

        nome = request.nome();
        valor = request.valor();
        quantidade = request.quantidade();
        tipo = request.tipo();

        PecaInsumoInput pecaInsumoInput = new PecaInsumoInput( nome, valor, quantidade, tipo );

        return pecaInsumoInput;
    }

    @Override
    public PecaInsumoResponse toResponse(PecaInsumoOutput output) {
        if ( output == null ) {
            return null;
        }

        Long id = null;
        String nome = null;
        BigDecimal valor = null;
        int quantidade = 0;
        CategoriaPecaInsumo tipo = null;

        id = output.id();
        nome = output.nome();
        valor = output.valor();
        quantidade = output.quantidade();
        tipo = output.tipo();

        PecaInsumoResponse pecaInsumoResponse = new PecaInsumoResponse( id, nome, valor, quantidade, tipo );

        return pecaInsumoResponse;
    }
}
