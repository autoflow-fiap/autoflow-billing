package com.autoflowbilling.application.usecases.ordemservico.reparoadicional;

import com.autoflowbilling.application.gateway.OrcamentoPublicacaoGateway;
import com.autoflowbilling.application.output.orcamento.OrcamentoPublicacao;
import org.springframework.stereotype.Service;

@Service
public class PublicarOrcamentoReparoAdicionalService {

    private final OrcamentoPublicacaoGateway gateway;

    public PublicarOrcamentoReparoAdicionalService(OrcamentoPublicacaoGateway gateway) {
        this.gateway = gateway;
    }

    public OrcamentoPublicacao publicar(Long orcamentoId) {
        return gateway.publicarComLinks(orcamentoId);
    }
}
