package com.autoflowbilling.infrastructure.persistence.entity.orcamento;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/** Identidade local do agregado Billing para uma OS externa; não é uma FK para o banco de Atendimento. */
@Entity
@Table(name = "billing_order_identity")
@Getter
@Setter
@NoArgsConstructor
public class BillingOrderIdentityEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "os_id", nullable = false, unique = true)
    private UUID osId;

    @Column(name = "filial_id", nullable = false)
    private UUID filialId;
}
