package com.autoflowbilling.infrastructure.persistence.repository;

import com.autoflowbilling.infrastructure.persistence.entity.orcamento.BillingOrderIdentityEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BillingOrderIdentityRepository extends JpaRepository<BillingOrderIdentityEntity, Long> {
    Optional<BillingOrderIdentityEntity> findByOsId(UUID osId);
}
