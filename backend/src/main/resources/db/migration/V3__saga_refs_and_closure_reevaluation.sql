-- Inbox deduplica por mensagem; o reenvio de reconciliacao do fechamento chega com nova mensagem
-- e a mesma chave de idempotencia de negocio, e precisa ser reavaliado.
ALTER TABLE billing_inbox DROP CONSTRAINT IF EXISTS billing_inbox_tipo_mensagem_chave_idempotencia_key;
CREATE INDEX IF NOT EXISTS idx_billing_inbox_tipo_chave ON billing_inbox (tipo_mensagem, chave_idempotencia);

-- Um closureId novo e permitido apos conflito comercial; a unicidade vale so para fechamentos confirmados.
ALTER TABLE billing_closure DROP CONSTRAINT IF EXISTS billing_closure_ordem_servico_id_key;
CREATE UNIQUE INDEX IF NOT EXISTS uq_billing_closure_confirmed_os
    ON billing_closure (ordem_servico_id) WHERE status = 'CONFIRMED';

-- Correlacao da Saga e do adicional que originaram o orcamento (propagados nos fatos publicados).
CREATE TABLE IF NOT EXISTS orcamento_saga_ref (
    orcamento_id BIGINT PRIMARY KEY REFERENCES orcamento(id) ON DELETE CASCADE,
    saga_id VARCHAR(64),
    correlation_id VARCHAR(64),
    additional_request_id VARCHAR(64)
);
CREATE UNIQUE INDEX IF NOT EXISTS uq_orcamento_saga_ref_additional
    ON orcamento_saga_ref (additional_request_id) WHERE additional_request_id IS NOT NULL;
