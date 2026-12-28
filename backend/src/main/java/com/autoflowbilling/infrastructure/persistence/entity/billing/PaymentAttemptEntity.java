package com.autoflowbilling.infrastructure.persistence.entity.billing;

import com.autoflowbilling.domain.billing.AttemptStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_attempt")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentAttemptEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "obligation_id", nullable = false)
    private Long obligationId;
    @Column(name = "attempt_key", nullable = false)
    private String attemptKey;
    @Column(name = "external_payment_id")
    private String externalPaymentId;
    private BigDecimal valor;
    private String moeda;
    @Enumerated(EnumType.STRING)
    private AttemptStatus status;
    @Column(name = "provider_status")
    private String providerStatus;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    @Column(name = "reconciled_at")
    private LocalDateTime reconciledAt;
    @Column(name = "attempt_payload", columnDefinition = "text")
    private String attemptPayload;
    @Column(name = "provider_response", columnDefinition = "text")
    private String providerResponse;
}
