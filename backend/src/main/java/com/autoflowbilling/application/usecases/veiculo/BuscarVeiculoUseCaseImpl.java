package com.autoflowbilling.application.usecases.veiculo;

import com.autoflowbilling.application.exception.VeiculoNaoEncontradoException;
import com.autoflowbilling.application.gateway.VeiculoGateway;
import com.autoflowbilling.application.output.veiculo.VeiculoOutput;
import com.autoflowbilling.application.port.in.veiculo.BuscarVeiculoUseCase;
import com.autoflowbilling.application.security.AuthorizationService;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class BuscarVeiculoUseCaseImpl implements BuscarVeiculoUseCase {

    private final VeiculoGateway veiculoGateway;
    private final AuthorizationService authorizationService;

    @Override
    public VeiculoOutput execute(Long id) {
        VeiculoOutput veiculo = veiculoGateway.findById(id)
                .orElseThrow(() -> new VeiculoNaoEncontradoException(
                        "Veículo não encontrado com o ID: " + id));

        authorizationService.validarPermissao(veiculo);
        return veiculo;
    }
}
