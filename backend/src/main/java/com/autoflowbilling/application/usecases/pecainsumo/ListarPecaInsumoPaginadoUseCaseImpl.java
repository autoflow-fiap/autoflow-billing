package com.autoflowbilling.application.usecases.pecainsumo;

import com.autoflowbilling.application.gateway.PecaInsumoGateway;
import com.autoflowbilling.application.input.PageQuery;
import com.autoflowbilling.application.input.pecainsumo.PecaInsumoFiltro;
import com.autoflowbilling.application.output.PageResult;
import com.autoflowbilling.application.output.pecainsumo.PecaInsumoOutput;
import com.autoflowbilling.application.port.in.pecainsumo.ListarPecaInsumoPaginadoUseCase;
import com.autoflowbilling.domain.pecainsumo.CategoriaPecaInsumo;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class ListarPecaInsumoPaginadoUseCaseImpl implements ListarPecaInsumoPaginadoUseCase {

    private final PecaInsumoGateway pecaInsumoGateway;

    @Override
    public PageResult<PecaInsumoOutput> execute(
            PageQuery pageQuery,
            String nome,
            CategoriaPecaInsumo tipo) {
        return pecaInsumoGateway.findAll(new PecaInsumoFiltro(nome, tipo), pageQuery);
    }
}
