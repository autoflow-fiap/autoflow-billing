package com.autoflowbilling.application.usecases.ordemservico;

import com.autoflowbilling.application.gateway.OrcamentoGateway;
import com.autoflowbilling.application.gateway.OrcamentoVersioningGateway;
import com.autoflowbilling.application.usecases.orcamento.OrcamentoFactory;
import com.autoflowbilling.domain.orcamento.Orcamento;
import com.autoflowbilling.domain.orcamento.TipoOrcamento;
import com.autoflowbilling.domain.ordemservico.OrdemServico;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CriarOrcamentoDiagnosticoService {

    private final OrcamentoVersioningGateway versioningGateway;
    private final OrcamentoFactory orcamentoFactory;
    private final OrcamentoGateway orcamentoGateway;

    public CriarOrcamentoDiagnosticoService(
            OrcamentoVersioningGateway versioningGateway,
            OrcamentoFactory orcamentoFactory,
            OrcamentoGateway orcamentoGateway) {
        this.versioningGateway = versioningGateway;
        this.orcamentoFactory = orcamentoFactory;
        this.orcamentoGateway = orcamentoGateway;
    }

    public Orcamento criar(OrdemServico ordemServico, String numeroOs, LocalDateTime dataHora) {
        int versao = versioningGateway.proximaVersaoPorNumeroOs(numeroOs, TipoOrcamento.PRINCIPAL);
        Orcamento orcamento = orcamentoFactory.criarPrincipalDisponivel(ordemServico, versao, dataHora);
        return orcamentoGateway.save(orcamento);
    }
}
