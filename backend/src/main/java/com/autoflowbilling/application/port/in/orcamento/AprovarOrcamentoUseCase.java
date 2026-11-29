package com.autoflowbilling.application.port.in.orcamento;

import com.autoflowbilling.domain.orcamento.Orcamento;

public interface AprovarOrcamentoUseCase {
    Orcamento execute(Orcamento orcamento, String assinaturaNome);
}
