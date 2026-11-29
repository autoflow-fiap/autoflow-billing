package com.autoflowbilling.application.usecases.ordemservico;

import com.autoflowbilling.application.gateway.MetricsGateway;
import com.autoflowbilling.application.output.ordemservico.TempoMedioOrdemServicoOutput;
import com.autoflowbilling.application.port.in.ordemservico.CalcularTempoMedioOrdemServicoUseCase;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CalcularTempoMedioOrdemServicoUseCaseImpl implements CalcularTempoMedioOrdemServicoUseCase {

    private final MetricsGateway metricsGateway;

    @Override
    public TempoMedioOrdemServicoOutput execute() {
        MetricsGateway.TempoMedioOrdemServicoData metrica =
                metricsGateway.calcularTempoMedioOrdensServico();
        Double segundos = metrica.tempoMedioSegundos();

        return new TempoMedioOrdemServicoOutput(
                metrica.quantidadeOrdensFinalizadas(),
                segundos,
                segundos == null ? null : segundos / 60,
                segundos == null ? null : segundos / 3600
        );
    }
}
