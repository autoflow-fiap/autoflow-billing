package com.autoflowbilling.domain.orcamento;

import java.util.UUID;

public record BillingOrderIdentity(Long id, UUID osId, UUID filialId) {
}
