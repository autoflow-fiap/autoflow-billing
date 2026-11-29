package com.autoflowbilling.application.gateway;

import com.autoflowbilling.application.output.ordemservico.acompanhamento.TokenAcompanhamentoOutput;

public interface TokenAcompanhamentoGateway {

    TokenAcompanhamentoOutput gerar();

    String calcularHash(String token);
}