package com.autoflowbilling.application.usecases.ordemservico;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.gateway.OrcamentoGateway;
import com.autoflowbilling.application.gateway.OrdemServicoGateway;
import com.autoflowbilling.application.output.ordemservico.OrdemServicoDetalheOutput;
import com.autoflowbilling.application.port.in.ordemservico.DetalharOrdemServicoUseCase;
import com.autoflowbilling.domain.orcamento.StatusOrcamento;
import com.autoflowbilling.domain.ordemservico.OrdemServico;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class DetalharOrdemServicoUseCaseImpl implements DetalharOrdemServicoUseCase {

    private final OrdemServicoGateway ordemServicoGateway;
    private final OrcamentoGateway orcamentoGateway;

    @Override
    public OrdemServicoDetalheOutput execute(String numeroOs) {
        OrdemServico ordemServico = ordemServicoGateway.findByNumeroOs(numeroOs)
                .orElseThrow(() -> ApplicationException.notFound(
                        "Ordem de serviço não encontrada."
                ));
        var orcamento = orcamentoGateway.findByNumeroOsAndStatus(numeroOs, StatusOrcamento.DISPONIVEL)
                .or(() -> orcamentoGateway.findTopByNumeroOsOrderByVersaoDesc(numeroOs))
                .orElse(null);
        return new OrdemServicoDetalheOutput(ordemServico, orcamento);
    }
}
