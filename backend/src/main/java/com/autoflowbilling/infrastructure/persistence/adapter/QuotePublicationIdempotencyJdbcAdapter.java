package com.autoflowbilling.infrastructure.persistence.adapter;

import com.autoflowbilling.application.port.out.QuotePublicationIdempotencyPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class QuotePublicationIdempotencyJdbcAdapter implements QuotePublicationIdempotencyPort {
    private final JdbcTemplate jdbcTemplate;

    public QuotePublicationIdempotencyJdbcAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public ClaimResult claim(String idempotencyKey, String contentFingerprint) {
        int inserted = jdbcTemplate.update("""
                insert into billing_quote_publication_idempotency (idempotency_key, content_fingerprint)
                values (?, ?)
                on conflict (idempotency_key) do nothing
                """, idempotencyKey, contentFingerprint);
        if (inserted == 1) {
            return ClaimResult.CLAIMED;
        }

        String persistedFingerprint = jdbcTemplate.queryForObject("""
                select content_fingerprint
                from billing_quote_publication_idempotency
                where idempotency_key = ?
                for update
                """, String.class, idempotencyKey);
        return contentFingerprint.equals(persistedFingerprint) ? ClaimResult.DUPLICATE : ClaimResult.CONFLICT;
    }
}
