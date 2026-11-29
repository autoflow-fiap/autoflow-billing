package com.autoflowbilling.application.port.in.pecainsumo;

import com.autoflowbilling.domain.ordemservico.ItemNecessario;

import java.util.List;

public interface ConsultarDisponibilidadeEstoqueUseCase {
    List<ItemNecessario> execute(List<ItemNecessario> itensNecessarios);
}
