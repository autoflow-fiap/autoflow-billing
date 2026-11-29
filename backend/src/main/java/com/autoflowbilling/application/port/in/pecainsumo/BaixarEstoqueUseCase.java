package com.autoflowbilling.application.port.in.pecainsumo;

import com.autoflowbilling.domain.ordemservico.ItemNecessario;

import java.util.List;

public interface BaixarEstoqueUseCase {
    List<ItemNecessario> execute(List<ItemNecessario> itens);
}
