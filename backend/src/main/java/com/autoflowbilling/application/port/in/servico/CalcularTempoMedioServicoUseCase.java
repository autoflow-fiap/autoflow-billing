package com.autoflowbilling.application.port.in.servico;

import com.autoflowbilling.application.output.servico.TempoMedioServicoMetricaOutput;

import java.util.List;

public interface CalcularTempoMedioServicoUseCase {
    List<TempoMedioServicoMetricaOutput> execute();
}
