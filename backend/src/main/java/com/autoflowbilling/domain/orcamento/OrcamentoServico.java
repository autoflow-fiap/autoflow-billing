package com.autoflowbilling.domain.orcamento;

import java.math.BigDecimal;

public class OrcamentoServico {

    private Long servicoId;

    private String nome;

    private BigDecimal valor;

    private BigDecimal quantidade;

    private BigDecimal valorUnitario;

    private String moeda;

    public OrcamentoServico() {
    }

    public OrcamentoServico(Long servicoId, String nome, BigDecimal valor) {
        this.servicoId = servicoId;
        this.nome = nome;
        this.valor = valor;
    }

    public OrcamentoServico(Long servicoId, String nome, BigDecimal valor,
                            BigDecimal quantidade, BigDecimal valorUnitario, String moeda) {
        this.servicoId = servicoId;
        this.nome = nome;
        this.valor = valor;
        this.quantidade = quantidade;
        this.valorUnitario = valorUnitario;
        this.moeda = moeda;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Long getServicoId() {
        return servicoId;
    }

    public void setServicoId(Long servicoId) {
        this.servicoId = servicoId;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(BigDecimal quantidade) {
        this.quantidade = quantidade;
    }

    public BigDecimal getValorUnitario() {
        return valorUnitario;
    }

    public void setValorUnitario(BigDecimal valorUnitario) {
        this.valorUnitario = valorUnitario;
    }

    public String getMoeda() {
        return moeda;
    }

    public void setMoeda(String moeda) {
        this.moeda = moeda;
    }

    public static final class Builder {
        private Long servicoId;
        private String nome;
        private BigDecimal valor;
        private BigDecimal quantidade;
        private BigDecimal valorUnitario;
        private String moeda;

        public Builder servicoId(Long servicoId) {
            this.servicoId = servicoId;
            return this;
        }

        public Builder nome(String nome) {
            this.nome = nome;
            return this;
        }

        public Builder valor(BigDecimal valor) {
            this.valor = valor;
            return this;
        }

        public Builder quantidade(BigDecimal quantidade) {
            this.quantidade = quantidade;
            return this;
        }

        public Builder valorUnitario(BigDecimal valorUnitario) {
            this.valorUnitario = valorUnitario;
            return this;
        }

        public Builder moeda(String moeda) {
            this.moeda = moeda;
            return this;
        }

        public OrcamentoServico build() {
            return new OrcamentoServico(servicoId, nome, valor, quantidade, valorUnitario, moeda);
        }
    }
}
