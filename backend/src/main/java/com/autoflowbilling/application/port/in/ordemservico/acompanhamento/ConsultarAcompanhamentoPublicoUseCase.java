package com.autoflowbilling.application.port.in.ordemservico.acompanhamento;

import com.autoflowbilling.application.output.ordemservico.acompanhamento.AcompanhamentoPublicoOutput;

public interface ConsultarAcompanhamentoPublicoUseCase {
    AcompanhamentoPublicoOutput execute(String token);
}
