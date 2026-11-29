package com.autoflowbilling.application.port.in.orcamento;

import com.autoflowbilling.domain.orcamento.Orcamento;

public interface ConsultarOrcamentoDaOsUseCase {
    Orcamento execute(Long id, String numeroOs);
}
