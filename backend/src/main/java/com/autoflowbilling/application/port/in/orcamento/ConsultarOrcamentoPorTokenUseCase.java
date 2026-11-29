package com.autoflowbilling.application.port.in.orcamento;

import com.autoflowbilling.domain.orcamento.Orcamento;

public interface ConsultarOrcamentoPorTokenUseCase {
    Orcamento execute(Long id, String token);
}
