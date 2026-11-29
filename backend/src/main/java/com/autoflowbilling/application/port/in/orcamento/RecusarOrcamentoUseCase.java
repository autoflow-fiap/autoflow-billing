package com.autoflowbilling.application.port.in.orcamento;

import com.autoflowbilling.domain.orcamento.Orcamento;

public interface RecusarOrcamentoUseCase {
    Orcamento execute(Orcamento orcamento, String motivo, String assinaturaNome);
}
