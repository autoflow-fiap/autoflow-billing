package com.autoflowbilling.application.port.in.ordemservico;

import com.autoflowbilling.application.input.PageQuery;
import com.autoflowbilling.application.input.ordemservico.OrdemServicoFiltroInput;
import com.autoflowbilling.application.output.PageResult;
import com.autoflowbilling.domain.ordemservico.OrdemServico;

public interface ListarOrdensServicoUseCase {
    PageResult<OrdemServico> execute(
            OrdemServicoFiltroInput filtro,
            PageQuery pageQuery,
            String emailUsuarioLogado);
}
