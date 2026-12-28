package com.autoflowbilling.infrastructure.persistence.entity.orcamento;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "orcamento_saga_ref")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrcamentoSagaRefEntity {
    @Id
    @Column(name = "orcamento_id")
    private Long orcamentoId;
    @Column(name = "saga_id")
    private String sagaId;
    @Column(name = "correlation_id")
    private String correlationId;
    @Column(name = "additional_request_id")
    private String additionalRequestId;
}
