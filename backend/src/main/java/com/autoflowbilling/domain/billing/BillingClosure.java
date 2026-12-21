package com.autoflowbilling.domain.billing;

import java.time.LocalDateTime;

public record BillingClosure(
        String closureId,
        Long ordemServicoId,
        String numeroOs,
        String snapshotHash,
        ClosureStatus status,
        String motivo,
        LocalDateTime criadoEm,
        LocalDateTime resolvidoEm
) {
}
