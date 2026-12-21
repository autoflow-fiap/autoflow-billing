package com.autoflowbilling.infrastructure.persistence.repository;

import com.autoflowbilling.infrastructure.persistence.entity.billing.BillingClosureEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BillingClosureRepository extends JpaRepository<BillingClosureEntity, String> {
    Optional<BillingClosureEntity> findByOrdemServicoId(Long ordemServicoId);
}
