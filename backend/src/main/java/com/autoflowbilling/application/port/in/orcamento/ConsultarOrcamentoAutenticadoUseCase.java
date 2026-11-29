package com.autoflowbilling.application.port.in.orcamento;

import com.autoflowbilling.domain.orcamento.Orcamento;

public interface ConsultarOrcamentoAutenticadoUseCase {
    Orcamento execute(Long id, String email);
}
