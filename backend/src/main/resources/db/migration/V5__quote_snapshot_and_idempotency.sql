ALTER TABLE orcamento
    ADD COLUMN filial_id UUID,
    ADD COLUMN referencia_origem_tipo VARCHAR(32),
    ADD COLUMN referencia_origem_id UUID,
    ADD COLUMN referencia_origem_revisao INTEGER,
    ADD COLUMN moeda VARCHAR(3);

ALTER TABLE orcamento_servico_item
    ADD COLUMN quantidade NUMERIC,
    ADD COLUMN valor_unitario NUMERIC(19, 2),
    ADD COLUMN moeda VARCHAR(3);

CREATE TABLE billing_quote_publication_idempotency (
    idempotency_key VARCHAR(128) PRIMARY KEY,
    content_fingerprint CHAR(64) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
