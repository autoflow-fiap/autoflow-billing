package com.autoflowbilling.infrastructure.persistence.entity.orcamento;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrcamentoServicoPersistenceEntity {
    @Column(name = "servico_id", nullable = false)
    private Long servicoId;
    @Column(nullable = false)
    private String nome;
    @Column(nullable = false)
    private BigDecimal valor;
    @Column(name = "quantidade")
    private BigDecimal quantidade;
    @Column(name = "valor_unitario")
    private BigDecimal valorUnitario;
    @Column(name = "moeda", length = 3)
    private String moeda;
}
