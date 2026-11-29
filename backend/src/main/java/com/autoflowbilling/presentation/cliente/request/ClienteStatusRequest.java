package com.autoflowbilling.presentation.cliente.request;

import com.autoflowbilling.domain.cliente.ClienteStatus;
import jakarta.validation.constraints.NotNull;

public record ClienteStatusRequest(
        @NotNull(message = "O status é obrigatório") ClienteStatus status
) {
}
