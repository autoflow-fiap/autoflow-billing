package com.autoflowbilling.application.port.in.ordemservico;

import com.autoflowbilling.domain.ordemservico.OrdemServico;
import com.autoflowbilling.domain.ordemservico.ServicoSolicitado;

import java.util.List;

public interface IncluirServicosUseCase {
    OrdemServico execute(String numeroOs, List<ServicoSolicitado> servicos, String emailUsuarioLogado);
}
