package com.autoflowbilling.infrastructure.persistence.entity.billing;

import com.autoflowbilling.domain.billing.ClosureStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "billing_closure")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BillingClosureEntity {
    @Id @Column(name = "closure_id")
    private String closureId;
    @Column(name = "ordem_servico_id", nullable = false)
    private Long ordemServicoId;
    @Column(name = "numero_os", nullable = false)
    private String numeroOs;
    @Column(name = "snapshot_hash", nullable = false)
    private String snapshotHash;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClosureStatus status;
    private String motivo;
    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;
    @Column(name = "resolvido_em")
    private LocalDateTime resolvidoEm;
}
