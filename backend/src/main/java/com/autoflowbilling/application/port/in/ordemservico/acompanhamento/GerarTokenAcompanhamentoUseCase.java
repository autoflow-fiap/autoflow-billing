package com.autoflowbilling.application.port.in.ordemservico.acompanhamento;

import com.autoflowbilling.application.output.ordemservico.acompanhamento.TokenAcompanhamentoOutput;

public interface GerarTokenAcompanhamentoUseCase {
    TokenAcompanhamentoOutput execute(Long ordemServicoId);
}
