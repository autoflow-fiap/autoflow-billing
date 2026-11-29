package com.autoflowbilling.presentation.ordemservico.response;

import com.autoflowbilling.domain.orcamento.Orcamento;
import com.autoflowbilling.domain.ordemservico.OrdemServico;
import com.autoflowbilling.domain.ordemservico.StatusOrdemServico;
import com.autoflowbilling.presentation.ordemservico.acompanhamento.response.OrcamentoResumoResponse;

import java.time.LocalDateTime;
import java.util.List;

public record OrdemServicoDetalheResponse(
        Long id,
        String numeroOs,
        StatusOrdemServico status,
        LocalDateTime dataAbertura,
        LocalDateTime ultimaAtualizacao,
        LocalDateTime execucaoIniciadaEm,
        LocalDateTime finalizadaEm,
        LocalDateTime entregueEm,
        ClienteOrdemServicoResponse cliente,
        VeiculoOrdemServicoResponse veiculo,
        List<ServicoOsResponse> servicos,
        OrcamentoResumoResponse orcamentoAtual,
        DiagnosticoDetalheResponse diagnostico
) {
    public static OrdemServicoDetalheResponse fromDomain(
            OrdemServico os,
            Orcamento orcamentoAtual
    ) {
        return new OrdemServicoDetalheResponse(
                os.getId(),
                os.getNumeroOs(),
                os.getStatus(),
                os.getDataAbertura(),
                os.getUltimaAtualizacao(),
                os.getExecucaoIniciadaEm(),
                os.getFinalizadaEm(),
                os.getEntregueEm(),
                ClienteOrdemServicoResponse.fromDomain(os),
                VeiculoOrdemServicoResponse.fromDomain(os),
                os.getServicosSolicitados().stream()
                        .map(ServicoOsResponse::fromDomain)
                        .toList(),
                orcamentoAtual == null ? null : OrcamentoResumoResponse.from(orcamentoAtual),
                DiagnosticoDetalheResponse.fromDomain(os.getDiagnostico())
        );
    }
}
