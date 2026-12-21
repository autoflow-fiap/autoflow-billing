CREATE TABLE IF NOT EXISTS orcamento (
    id BIGSERIAL PRIMARY KEY,
    ordem_servico_id BIGINT NOT NULL,
    numero_os VARCHAR(50) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    versao INTEGER NOT NULL,
    status VARCHAR(20) NOT NULL,
    criado_em TIMESTAMP NOT NULL,
    disponibilizado_em TIMESTAMP,
    total_servicos NUMERIC(19,2) NOT NULL,
    total_itens NUMERIC(19,2) NOT NULL,
    total_geral NUMERIC(19,2) NOT NULL,
    public_token_hash VARCHAR(64),
    public_token_expira_em TIMESTAMP,
    aprovado_em TIMESTAMP,
    reprovado_em TIMESTAMP,
    assinatura_nome VARCHAR(120),
    recusa_motivo VARCHAR(500),
    cliente_nome VARCHAR(200) NOT NULL,
    cliente_cpf_cnpj VARCHAR(20) NOT NULL,
    cliente_email VARCHAR(200) NOT NULL,
    cliente_telefone VARCHAR(50),
    veiculo_placa VARCHAR(20) NOT NULL,
    veiculo_marca VARCHAR(100),
    veiculo_modelo VARCHAR(100),
    veiculo_ano INTEGER,
    UNIQUE (ordem_servico_id, tipo, versao)
);

CREATE TABLE IF NOT EXISTS orcamento_servico_item (
    orcamento_id BIGINT NOT NULL REFERENCES orcamento(id) ON DELETE CASCADE,
    ordem INTEGER NOT NULL,
    servico_id BIGINT,
    nome VARCHAR(200),
    valor NUMERIC(19,2),
    PRIMARY KEY (orcamento_id, ordem)
);

CREATE TABLE IF NOT EXISTS orcamento_item_necessario_item (
    orcamento_id BIGINT NOT NULL REFERENCES orcamento(id) ON DELETE CASCADE,
    ordem INTEGER NOT NULL,
    peca_insumo_id BIGINT,
    servico_os_id BIGINT,
    nome VARCHAR(200),
    tipo VARCHAR(20),
    valor_unitario NUMERIC(19,2),
    quantidade INTEGER,
    valor_total NUMERIC(19,2),
    PRIMARY KEY (orcamento_id, ordem)
);
