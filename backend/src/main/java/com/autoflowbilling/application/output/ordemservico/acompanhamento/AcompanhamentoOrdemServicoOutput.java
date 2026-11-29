package com.autoflowbilling.application.output.ordemservico.acompanhamento;

import com.autoflowbilling.domain.orcamento.StatusOrcamento;
import com.autoflowbilling.domain.ordemservico.StatusOrdemServico;

import java.time.LocalDateTime;
import java.util.List;

public record AcompanhamentoOrdemServicoOutput(
        String numeroOs,
        String placa,
        StatusOrdemServico statusAtual,
        LocalDateTime dataAbertura,
        LocalDateTime ultimaAtualizacao,
        List<ServicoSolicitadoOutput> servicosSolicitados,
        OrcamentoResumoOutput orcamentoAtual,
        StatusOrcamento situacaoAprovacao,
        String mensagemParaCliente,
        List<HistoricoStatusOsOutput> historicoStatus

) {
}
