package com.autoflowbilling.application.port.in.ordemservico;

import com.autoflowbilling.domain.ordemservico.OrdemServico;

public interface RegistrarLaudoUseCase {
    OrdemServico execute(String numeroOs, String emailUsuarioLogado, String laudo);
}
