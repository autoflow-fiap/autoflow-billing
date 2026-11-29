package com.autoflowbilling.application.port.in.ordemservico.acompanhamento;

import com.autoflowbilling.domain.ordemservico.OrdemServico;

public interface EnviarLinkAcompanhamentoUseCase {
    void execute(OrdemServico ordemServico, String token);
}
