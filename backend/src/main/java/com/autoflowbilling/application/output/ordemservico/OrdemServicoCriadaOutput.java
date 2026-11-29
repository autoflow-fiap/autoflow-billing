package com.autoflowbilling.application.output.ordemservico;

import com.autoflowbilling.domain.ordemservico.OrdemServico;

public record OrdemServicoCriadaOutput(OrdemServico ordemServico, String tokenAcompanhamento) {
}
