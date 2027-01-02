package com.autoflowbilling.application.port.out;

import com.autoflowbilling.domain.orcamento.BillingOrderIdentity;

import java.util.UUID;

public interface BillingOrderIdentityPort {
    BillingOrderIdentity getOrCreate(UUID osId, UUID filialId);
}
