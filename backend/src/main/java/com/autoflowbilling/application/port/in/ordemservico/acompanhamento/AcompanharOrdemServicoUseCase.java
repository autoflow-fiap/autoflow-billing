package com.autoflowbilling.application.port.in.ordemservico.acompanhamento;

import com.autoflowbilling.application.output.ordemservico.acompanhamento.AcompanhamentoOrdemServicoOutput;

import java.util.List;

public interface AcompanharOrdemServicoUseCase {
    List<AcompanhamentoOrdemServicoOutput> execute(String emailCliente);
}
