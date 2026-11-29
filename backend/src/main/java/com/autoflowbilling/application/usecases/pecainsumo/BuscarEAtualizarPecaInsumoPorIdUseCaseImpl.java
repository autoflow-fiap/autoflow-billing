package com.autoflowbilling.application.usecases.pecainsumo;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.gateway.PecaInsumoGateway;
import com.autoflowbilling.application.output.pecainsumo.PecaInsumoOutput;
import com.autoflowbilling.application.port.in.pecainsumo.BuscarEAtualizarPecaInsumoPorIdUseCase;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class BuscarEAtualizarPecaInsumoPorIdUseCaseImpl implements BuscarEAtualizarPecaInsumoPorIdUseCase {


    private final PecaInsumoGateway pecaInsumoGateway;

    @Override
    public PecaInsumoOutput execute(Long id) {

        return pecaInsumoGateway.findById(id).orElseThrow(() ->
                ApplicationException.notFound(
                        "Peça/Insumo não encontrado com o ID: " + id));

    }

}
