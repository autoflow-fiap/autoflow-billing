package com.autoflowbilling.domain.orcamento;

import java.util.Objects;
import java.util.UUID;

public record OrcamentoReferenciaIntegracao(
        UUID osId,
        UUID filialId,
        UUID idOrcamento,
        String tipoOrigem,
        UUID origemId,
        int revisaoOrigem
) {
    public OrcamentoReferenciaIntegracao {
        Objects.requireNonNull(osId, "osId");
        Objects.requireNonNull(idOrcamento, "idOrcamento");
        boolean hasOrigin = tipoOrigem != null || origemId != null || revisaoOrigem != 0;
        if (hasOrigin && (tipoOrigem == null || origemId == null || revisaoOrigem < 1)) {
            throw new IllegalArgumentException("A referência de origem deve ser informada por completo");
        }
    }
}
