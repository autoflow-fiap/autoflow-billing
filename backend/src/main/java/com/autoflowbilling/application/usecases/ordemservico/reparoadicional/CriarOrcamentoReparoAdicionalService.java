package com.autoflowbilling.application.usecases.ordemservico.reparoadicional;

import com.autoflowbilling.application.gateway.OrcamentoComplementarGateway;
import com.autoflowbilling.domain.orcamento.Orcamento;
import com.autoflowbilling.domain.ordemservico.OrdemServico;
import com.autoflowbilling.domain.ordemservico.reparoadicional.ReparoAdicional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CriarOrcamentoReparoAdicionalService {

    private final OrcamentoComplementarGateway gateway;

    public CriarOrcamentoReparoAdicionalService(OrcamentoComplementarGateway gateway) {
        this.gateway = gateway;
    }

    public Orcamento criar(OrdemServico ordemServico, ReparoAdicional reparo, LocalDateTime dataHora) {
        return gateway.criarESalvar(ordemServico, reparo, dataHora);
    }
}
