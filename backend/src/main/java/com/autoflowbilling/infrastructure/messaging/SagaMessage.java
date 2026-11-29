package com.autoflowbilling.infrastructure.messaging;

import java.time.OffsetDateTime;
import java.util.UUID;

public record SagaMessage(
        UUID eventId,
        String eventType,
        int schemaVersion,
        UUID sagaId,
        String correlationId,
        OffsetDateTime occurredAt,
        String businessReference,
        Object payload
) {
}
