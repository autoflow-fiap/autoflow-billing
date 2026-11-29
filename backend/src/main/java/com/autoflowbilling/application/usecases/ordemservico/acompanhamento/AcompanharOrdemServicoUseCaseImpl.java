package com.autoflowbilling.application.usecases.ordemservico.acompanhamento;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.gateway.HistoricoStatusOsGateway;
import com.autoflowbilling.application.gateway.OrcamentoGateway;
import com.autoflowbilling.application.gateway.OrdemServicoGateway;
import com.autoflowbilling.application.gateway.VeiculoClienteGateway;
import com.autoflowbilling.application.output.ordemservico.acompanhamento.AcompanhamentoOrdemServicoOutput;
import com.autoflowbilling.application.output.ordemservico.acompanhamento.HistoricoStatusOsOutput;
import com.autoflowbilling.application.output.ordemservico.acompanhamento.OrcamentoResumoOutput;
import com.autoflowbilling.application.output.ordemservico.acompanhamento.ServicoSolicitadoOutput;
import com.autoflowbilling.application.port.in.ordemservico.acompanhamento.AcompanharOrdemServicoUseCase;
import com.autoflowbilling.application.usecases.ordemservico.StatusOrdemServicoMensagemPolicy;
import com.autoflowbilling.domain.orcamento.Orcamento;
import com.autoflowbilling.domain.orcamento.StatusOrcamento;
import com.autoflowbilling.domain.ordemservico.HistoricoStatusOs;
import com.autoflowbilling.domain.ordemservico.OrdemServico;
import lombok.RequiredArgsConstructor;

import java.util.List;


@RequiredArgsConstructor
public class AcompanharOrdemServicoUseCaseImpl implements AcompanharOrdemServicoUseCase {

    private final VeiculoClienteGateway clienteGateway;
    private final OrdemServicoGateway ordemServicoGateway;
    private final OrcamentoGateway orcamentoGateway;
    private final HistoricoStatusOsGateway historicoStatusOsGateway;

    @Override
        public List<AcompanhamentoOrdemServicoOutput> execute(String emailCliente) {
                Long clienteId = clienteGateway.findIdByUsuarioEmail(emailCliente)
                .orElseThrow(() -> ApplicationException.notFound(
                        "Cliente autenticado não encontrado."));

        return ordemServicoGateway
                .findByClienteIdOrderByDataAberturaDesc(clienteId)
                .stream()
                .map(this::montarAcompanhamento)
                .toList();
    }

    private AcompanhamentoOrdemServicoOutput montarAcompanhamento(
            OrdemServico ordemServico) {
        Orcamento orcamentoAtual = buscarOrcamentoAtual(ordemServico.getNumeroOs());
        List<HistoricoStatusOs> historico = historicoStatusOsGateway
                .findByNumeroOsOrderByRegistradoEmAsc(ordemServico.getNumeroOs());

        return new AcompanhamentoOrdemServicoOutput(
                ordemServico.getNumeroOs(),
                ordemServico.getVeiculoPlaca(),
                ordemServico.getStatus(),
                ordemServico.getDataAbertura(),
                ordemServico.getUltimaAtualizacao(),
                ordemServico.getServicosSolicitados().stream()
                        .map(ServicoSolicitadoOutput::from)
                        .toList(),
                orcamentoAtual == null ? null : OrcamentoResumoOutput.from(orcamentoAtual),
                orcamentoAtual == null ? null : orcamentoAtual.getStatus(),
                StatusOrdemServicoMensagemPolicy.mensagem(ordemServico.getStatus()),
                historico.stream().map(HistoricoStatusOsOutput::from).toList());
    }

    private Orcamento buscarOrcamentoAtual(String numeroOs) {
        return orcamentoGateway.findByNumeroOsAndStatus(numeroOs, StatusOrcamento.DISPONIVEL)
                .or(() -> orcamentoGateway.findTopByNumeroOsOrderByVersaoDesc(numeroOs))
                .orElse(null);
    }
}
