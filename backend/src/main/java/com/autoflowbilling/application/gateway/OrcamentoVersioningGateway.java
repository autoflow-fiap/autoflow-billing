package com.autoflowbilling.application.gateway;

import com.autoflowbilling.domain.orcamento.TipoOrcamento;

public interface OrcamentoVersioningGateway {

    int proximaVersao(Long ordemServicoId, TipoOrcamento tipo);

    int proximaVersaoPorNumeroOs(String numeroOs, TipoOrcamento tipo);

    void substituirDisponivelAtual(Long ordemServicoId, TipoOrcamento tipo);
}
