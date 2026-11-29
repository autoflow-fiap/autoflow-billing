package com.autoflowbilling.application.gateway;

import com.autoflowbilling.application.output.orcamento.OrcamentoPublicacao;
import com.autoflowbilling.domain.orcamento.Orcamento;

public interface OrcamentoPublicacaoGateway {

    String publicar(Long orcamentoId);

    default OrcamentoPublicacao publicarComLinks(Long orcamentoId) {
        return new OrcamentoPublicacao(publicar(orcamentoId), null);
    }

    boolean validarToken(Orcamento orcamento, String token);
}
