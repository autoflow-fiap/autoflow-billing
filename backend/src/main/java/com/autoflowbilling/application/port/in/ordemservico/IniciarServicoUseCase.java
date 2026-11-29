package com.autoflowbilling.application.port.in.ordemservico;

import com.autoflowbilling.domain.ordemservico.OrdemServico;

public interface IniciarServicoUseCase {
    OrdemServico execute(String numeroOs, Long servicoId);
}
