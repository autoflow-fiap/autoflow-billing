CREATE TABLE billing_order_identity (
    id BIGSERIAL PRIMARY KEY,
    os_id UUID NOT NULL UNIQUE,
    filial_id UUID NOT NULL
);

ALTER TABLE orcamento
    ADD COLUMN os_id UUID,
    ADD COLUMN id_orcamento UUID;

CREATE UNIQUE INDEX uq_orcamento_fase4_id
    ON orcamento (id_orcamento)
    WHERE id_orcamento IS NOT NULL;

CREATE INDEX ix_orcamento_fase4_os
    ON orcamento (os_id, tipo, versao)
    WHERE os_id IS NOT NULL;
