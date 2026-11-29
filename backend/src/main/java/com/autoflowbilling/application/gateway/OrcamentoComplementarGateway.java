package com.autoflowbilling.application.gateway;

import com.autoflowbilling.domain.orcamento.Orcamento;
import com.autoflowbilling.domain.ordemservico.OrdemServico;
import com.autoflowbilling.domain.ordemservico.reparoadicional.ReparoAdicional;

import java.time.LocalDateTime;

public interface OrcamentoComplementarGateway {

    Orcamento criarESalvar(
            OrdemServico ordemServico,
            ReparoAdicional reparo,
            LocalDateTime criadoEm
    );
}
