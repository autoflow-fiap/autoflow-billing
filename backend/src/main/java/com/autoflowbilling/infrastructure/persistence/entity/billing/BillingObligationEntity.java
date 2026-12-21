package com.autoflowbilling.infrastructure.persistence.entity.billing;

import com.autoflowbilling.domain.billing.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "billing_obligation")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BillingObligationEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "ordem_servico_id", nullable = false, unique = true)
    private Long ordemServicoId;
    @Column(name = "closure_id", nullable = false, unique = true)
    private String closureId;
    private BigDecimal valor;
    private String moeda;
    @Enumerated(EnumType.STRING)
    private PaymentStatus status;
    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;
    @Column(name = "confirmado_em")
    private LocalDateTime confirmadoEm;
}
