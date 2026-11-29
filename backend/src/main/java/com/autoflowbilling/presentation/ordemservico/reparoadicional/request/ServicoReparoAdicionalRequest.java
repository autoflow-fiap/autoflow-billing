package com.autoflowbilling.presentation.ordemservico.reparoadicional.request;

import com.autoflowbilling.presentation.ordemservico.request.ItensNecessariosRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ServicoReparoAdicionalRequest(
        @NotNull Long servicoId,
        @NotEmpty List<@Valid ItensNecessariosRequest> itensNecessarios
) {
}
