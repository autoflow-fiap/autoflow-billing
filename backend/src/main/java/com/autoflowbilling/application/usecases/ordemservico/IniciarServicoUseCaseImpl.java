package com.autoflowbilling.application.usecases.ordemservico;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.gateway.OrdemServicoGateway;
import com.autoflowbilling.application.port.in.ordemservico.IniciarServicoUseCase;
import com.autoflowbilling.application.port.in.pecainsumo.BaixarEstoqueUseCase;
import com.autoflowbilling.application.transaction.TransactionalUseCase;
import com.autoflowbilling.domain.ordemservico.OrdemServico;
import com.autoflowbilling.domain.ordemservico.ServicoSolicitado;
import com.autoflowbilling.domain.ordemservico.StatusOrdemServico;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;


@RequiredArgsConstructor
public class IniciarServicoUseCaseImpl implements IniciarServicoUseCase {
    private final OrdemServicoGateway ordemServicoGateway;
    private final BaixarEstoqueUseCase baixarEstoqueUseCase;
    private final Clock clock;

    @TransactionalUseCase
    @Override
    public OrdemServico execute(String numeroOs, Long servicoId) {
        OrdemServico os = ordemServicoGateway.findByNumeroOsForUpdate(numeroOs)
                .orElseThrow(() -> ApplicationException.notFound("Ordem de serviço não encontrada."));
        if (!StatusOrdemServico.EM_EXECUCAO.equals(os.getStatus())) {
            throw new IllegalStateException("O serviço só pode ser iniciado após a aprovação do orçamento.");
        }
        ServicoSolicitado servico = os.buscarServicoSolicitado(servicoId);
        servico.validarPodeIniciar(os.getStatus());
        servico.iniciar(baixarEstoqueUseCase.execute(servico.getItensNecessarios()), LocalDateTime.now(clock));
        return ordemServicoGateway.save(os);
    }
}
