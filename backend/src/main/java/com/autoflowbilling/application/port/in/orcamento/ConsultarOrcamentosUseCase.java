package com.autoflowbilling.application.port.in.orcamento;

import com.autoflowbilling.application.input.orcamento.OrcamentoFiltro;
import com.autoflowbilling.domain.orcamento.Orcamento;

import java.util.List;

public interface ConsultarOrcamentosUseCase {
    List<Orcamento> execute(String emailUsuario, OrcamentoFiltro filtro);
}
