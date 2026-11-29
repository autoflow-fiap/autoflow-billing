package com.autoflowbilling.presentation.ordemservico.request;

public record IncluirMecanicoRequest(
        Long mecanicoId,
        String mecanicoEmail
) {
}
