package com.autoflowbilling.application.port.out;

public interface QuotePublicationIdempotencyPort {
    ClaimResult claim(String idempotencyKey, String contentFingerprint);

    enum ClaimResult {
        CLAIMED,
        DUPLICATE,
        CONFLICT
    }
}
