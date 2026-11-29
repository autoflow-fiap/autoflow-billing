package com.autoflowbilling.application.gateway;

import com.autoflowbilling.domain.orcamento.Orcamento;

public interface OrcamentoDocumentoGateway {

    byte[] gerarPdf(Orcamento orcamento);
}
