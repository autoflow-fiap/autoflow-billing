package com.autoflowbilling.application.usecases.pecainsumo;

import com.autoflowbilling.application.gateway.PecaInsumoGateway;
import com.autoflowbilling.application.output.pecainsumo.PecaInsumoOutput;
import com.autoflowbilling.application.port.in.pecainsumo.ListarPecaInsumoUseCase;
import lombok.RequiredArgsConstructor;

import java.util.List;


@RequiredArgsConstructor
public class ListarPecaInsumoUseCaseImpl implements ListarPecaInsumoUseCase {

    private final PecaInsumoGateway pecaInsumoGateway;

    @Override
    public List<PecaInsumoOutput> execute() {
        return pecaInsumoGateway.findAll();
    }
}
