package com.autoflowbilling.application.gateway;

import com.autoflowbilling.domain.ordemservico.HistoricoStatusOs;

import java.util.List;

public interface HistoricoStatusOsGateway {

    HistoricoStatusOs save(HistoricoStatusOs historico);

    List<HistoricoStatusOs> findByOrdemServicoIdOrderByRegistradoEmAsc(
            Long ordemServicoId);

    List<HistoricoStatusOs> findByNumeroOsOrderByRegistradoEmAsc(
            String numeroOs);
}
