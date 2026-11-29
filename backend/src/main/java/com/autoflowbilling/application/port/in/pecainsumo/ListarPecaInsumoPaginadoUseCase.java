package com.autoflowbilling.application.port.in.pecainsumo;

import com.autoflowbilling.application.input.PageQuery;
import com.autoflowbilling.application.output.PageResult;
import com.autoflowbilling.application.output.pecainsumo.PecaInsumoOutput;
import com.autoflowbilling.domain.pecainsumo.CategoriaPecaInsumo;

public interface ListarPecaInsumoPaginadoUseCase {
    PageResult<PecaInsumoOutput> execute(PageQuery pageQuery, String nome, CategoriaPecaInsumo tipo);
}
