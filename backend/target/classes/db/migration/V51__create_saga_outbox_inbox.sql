CREATE TABLE saga_instance (
    id UUID PRIMARY KEY,
    saga_type VARCHAR(100) NOT NULL,
    correlation_id VARCHAR(100) NOT NULL,
    status VARCHAR(30) NOT NULL,
    current_step VARCHAR(100),
    business_reference VARCHAR(100),
    failure_reason TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_saga_instance_status ON saga_instance(status);
CREATE INDEX idx_saga_instance_correlation ON saga_instance(correlation_id);

CREATE TABLE saga_outbox (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    schema_version INTEGER NOT NULL,
    saga_id UUID,
    correlation_id VARCHAR(100) NOT NULL,
    destination_queue VARCHAR(255) NOT NULL,
    payload TEXT NOT NULL,
    status VARCHAR(30) NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    published_at TIMESTAMPTZ,
    retry_count INTEGER NOT NULL DEFAULT 0,
    next_attempt_at TIMESTAMPTZ NOT NULL,
    last_error TEXT
);

CREATE INDEX idx_saga_outbox_pending ON saga_outbox(status, next_attempt_at);

CREATE TABLE saga_inbox (
    message_id VARCHAR(255) PRIMARY KEY,
    event_id UUID NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    saga_id UUID,
    correlation_id VARCHAR(100),
    received_at TIMESTAMPTZ NOT NULL,
    processed_at TIMESTAMPTZ,
    status VARCHAR(30) NOT NULL,
    error_message TEXT,
    UNIQUE (event_id)
);
