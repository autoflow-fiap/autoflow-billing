package com.autoflowbilling.infrastructure.persistence.repository;

import com.autoflowbilling.infrastructure.persistence.entity.integration.BillingInboxEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BillingInboxRepository extends JpaRepository<BillingInboxEntity, UUID> {
    Optional<BillingInboxEntity> findByTipoMensagemAndChaveIdempotencia(String tipo, String chave);
}
