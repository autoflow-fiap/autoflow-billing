package com.autoflowbilling.application.port.in.ordemservico;

import com.autoflowbilling.domain.ordemservico.OrdemServico;

public interface AtribuirMecanicoUseCase {
    OrdemServico execute(String numeroOs, Long mecanicoId, String mecanicoEmail);
}
