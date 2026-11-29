package com.autoflowbilling.application.usecases.ordemservico;

import com.autoflowbilling.application.gateway.HistoricoStatusOsGateway;
import com.autoflowbilling.domain.ordemservico.HistoricoStatusOs;
import com.autoflowbilling.domain.ordemservico.OrdemServico;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RegistrarHistoricoStatusOsService {

    private final HistoricoStatusOsGateway historicoGateway;
    private final Clock clock;

    public void registrar(OrdemServico ordemServico) {
        historicoGateway.save(HistoricoStatusOs.criar(
                ordemServico.getId(),
                ordemServico.getStatus(),
                StatusOrdemServicoMensagemPolicy.mensagem(ordemServico.getStatus()),
                ordemServico.getNumeroOs(), LocalDateTime.now(clock)));
    }
}
