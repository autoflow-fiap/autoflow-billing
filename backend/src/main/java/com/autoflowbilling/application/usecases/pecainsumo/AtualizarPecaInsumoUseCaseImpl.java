package com.autoflowbilling.application.usecases.pecainsumo;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.gateway.PecaInsumoGateway;
import com.autoflowbilling.application.input.pecainsumo.PecaInsumoInput;
import com.autoflowbilling.application.output.pecainsumo.PecaInsumoOutput;
import com.autoflowbilling.application.port.in.pecainsumo.AtualizarPecaInsumoUseCase;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class AtualizarPecaInsumoUseCaseImpl implements AtualizarPecaInsumoUseCase {

    private final PecaInsumoGateway pecaInsumoGateway;

    @Override
    public PecaInsumoOutput execute(
            Long id,
            PecaInsumoInput request) {

        pecaInsumoGateway.findById(id).orElseThrow(() ->
                ApplicationException.notFound(
                        "Peça/Insumo não encontrado com o ID: " + id));
        return pecaInsumoGateway.update(id, request);
    }
}
