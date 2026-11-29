package com.autoflowbilling.application.output.ordemservico.acompanhamento;

import com.autoflowbilling.domain.ordemservico.StatusOrdemServico;

import java.time.LocalDateTime;

public record AcompanhamentoPublicoOutput(
        String numeroOs,
        StatusOrdemServico status,
        LocalDateTime dataAbertura,
        LocalDateTime execucaoIniciadaEm,
        LocalDateTime finalizadaEm,
        LocalDateTime entregueEm,
        Long orcamentoId
) {
}
