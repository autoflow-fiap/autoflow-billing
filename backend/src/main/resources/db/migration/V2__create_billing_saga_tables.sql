CREATE TABLE billing_closure (
    closure_id VARCHAR(64) PRIMARY KEY,
    ordem_servico_id BIGINT NOT NULL,
    numero_os VARCHAR(50) NOT NULL,
    snapshot_hash VARCHAR(64) NOT NULL,
    status VARCHAR(20) NOT NULL,
    motivo TEXT,
    criado_em TIMESTAMP NOT NULL,
    resolvido_em TIMESTAMP,
    UNIQUE (ordem_servico_id)
);

CREATE TABLE billing_obligation (
    id BIGSERIAL PRIMARY KEY,
    ordem_servico_id BIGINT NOT NULL UNIQUE,
    closure_id VARCHAR(64) NOT NULL UNIQUE REFERENCES billing_closure(closure_id),
    valor NUMERIC(19,2) NOT NULL,
    moeda VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL,
    criado_em TIMESTAMP NOT NULL,
    confirmado_em TIMESTAMP
);

CREATE TABLE payment_attempt (
    id BIGSERIAL PRIMARY KEY,
    obligation_id BIGINT NOT NULL REFERENCES billing_obligation(id),
    attempt_key VARCHAR(64) NOT NULL,
    external_payment_id VARCHAR(128),
    valor NUMERIC(19,2) NOT NULL,
    moeda VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL,
    provider_status VARCHAR(50),
    created_at TIMESTAMP NOT NULL,
    reconciled_at TIMESTAMP,
    attempt_payload TEXT,
    provider_response TEXT,
    UNIQUE (obligation_id, attempt_key)
);

CREATE TABLE billing_inbox (
    mensagem_id UUID PRIMARY KEY,
    tipo_mensagem VARCHAR(100) NOT NULL,
    chave_idempotencia VARCHAR(128) NOT NULL,
    processado_em TIMESTAMP,
    payload_json TEXT NOT NULL,
    ultimo_erro TEXT,
    UNIQUE (tipo_mensagem, chave_idempotencia)
);

CREATE TABLE billing_outbox (
    mensagem_id UUID PRIMARY KEY,
    destino_fila VARCHAR(100) NOT NULL,
    tipo_mensagem VARCHAR(100) NOT NULL,
    chave_idempotencia VARCHAR(128) NOT NULL,
    payload_json TEXT NOT NULL,
    criado_em TIMESTAMP NOT NULL,
    enviado_em TIMESTAMP,
    proximo_envio_em TIMESTAMP,
    quantidade_tentativas INTEGER NOT NULL DEFAULT 0,
    ultimo_erro TEXT,
    quarentena_em TIMESTAMP,
    UNIQUE (tipo_mensagem, chave_idempotencia)
);
