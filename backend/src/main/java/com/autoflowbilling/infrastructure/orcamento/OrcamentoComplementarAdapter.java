package com.autoflowbilling.infrastructure.orcamento;

import com.autoflowbilling.application.gateway.OrcamentoComplementarGateway;
import com.autoflowbilling.application.gateway.OrcamentoGateway;
import com.autoflowbilling.application.gateway.OrcamentoVersioningGateway;
import com.autoflowbilling.application.usecases.orcamento.OrcamentoFactory;
import com.autoflowbilling.domain.orcamento.Orcamento;
import com.autoflowbilling.domain.orcamento.TipoOrcamento;
import com.autoflowbilling.domain.ordemservico.OrdemServico;
import com.autoflowbilling.domain.ordemservico.reparoadicional.ReparoAdicional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class OrcamentoComplementarAdapter implements OrcamentoComplementarGateway {

    private final OrcamentoVersioningGateway versioningGateway;
    private final OrcamentoFactory factory;
    private final OrcamentoGateway orcamentoGateway;

    @Override
    public Orcamento criarESalvar(
            OrdemServico ordemServico,
            ReparoAdicional reparo,
            LocalDateTime criadoEm
    ) {
        int versao = versioningGateway.proximaVersao(ordemServico.getId(), TipoOrcamento.COMPLEMENTAR);
        Orcamento orcamento = factory.criarAdicionalDisponivel(
                ordemServico,
                reparo,
                versao,
                criadoEm
        );
        return orcamentoGateway.save(orcamento);
    }
}
