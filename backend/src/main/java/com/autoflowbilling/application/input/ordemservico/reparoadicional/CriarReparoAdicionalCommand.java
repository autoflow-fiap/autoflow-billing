package com.autoflowbilling.application.input.ordemservico.reparoadicional;

import java.util.List;

public record CriarReparoAdicionalCommand(
        String numeroOs,
        String emailMecanico,
        List<ServicoReparoAdicionalCommand> servicos
) {
}
