package com.autoflowbilling.application.usecases.veiculo;

import com.autoflowbilling.application.exception.VeiculoDuplicadoException;
import com.autoflowbilling.application.exception.VeiculoNaoEncontradoException;
import com.autoflowbilling.application.gateway.VeiculoGateway;
import com.autoflowbilling.application.input.veiculo.VeiculoInput;
import com.autoflowbilling.application.output.veiculo.VeiculoOutput;
import com.autoflowbilling.application.policy.PlacaPolicy;
import com.autoflowbilling.application.port.in.veiculo.AtualizarVeiculoUseCase;
import com.autoflowbilling.application.security.AuthorizationService;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class AtualizarVeiculoUseCaseImpl implements AtualizarVeiculoUseCase {

    private final VeiculoGateway veiculoGateway;
    private final AuthorizationService authorizationService;

    @Override
    public VeiculoOutput execute(Long id, VeiculoInput input) {
        VeiculoOutput veiculo = buscarPorId(id);
        authorizationService.validarPermissao(veiculo);

        String placa = PlacaPolicy.normalizar(input.placa());
        veiculoGateway.findByPlaca(placa)
                .filter(outroVeiculo -> !outroVeiculo.id().equals(id))
                .ifPresent(outroVeiculo -> {
                    throw new VeiculoDuplicadoException("Placa já cadastrada");
                });

        VeiculoInput inputNormalizado = new VeiculoInput(
                input.marca(),
                input.ano(),
                placa,
                input.modelo());

        return veiculoGateway.update(id, inputNormalizado);
    }

    private VeiculoOutput buscarPorId(Long id) {
        return veiculoGateway.findById(id)
                .orElseThrow(() -> new VeiculoNaoEncontradoException(
                        "Veículo não encontrado com o ID: " + id));
    }
}
