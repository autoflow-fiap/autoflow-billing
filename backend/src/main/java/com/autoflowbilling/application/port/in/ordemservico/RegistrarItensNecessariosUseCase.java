package com.autoflowbilling.application.port.in.ordemservico;

import com.autoflowbilling.domain.ordemservico.ItemNecessario;
import com.autoflowbilling.domain.ordemservico.OrdemServico;

import java.util.List;

public interface RegistrarItensNecessariosUseCase {
    OrdemServico execute(
            String numeroOs,
            Long servicoId,
            String emailUsuarioLogado,
            List<ItemNecessario> itensNecessarios);
}
