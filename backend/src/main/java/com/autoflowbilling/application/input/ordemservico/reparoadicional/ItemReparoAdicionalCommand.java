package com.autoflowbilling.application.input.ordemservico.reparoadicional;

public record ItemReparoAdicionalCommand(
        Long pecaInsumoId,
        Integer quantidade
) {
}
