package com.autoflowbilling.application.output.ordemservico;

import com.autoflowbilling.domain.ordemservico.OrdemServico;

public record FinalizarDiagnosticoOutput(OrdemServico ordemServico, Long orcamentoId, String publicUrl) {
}
