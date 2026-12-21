package com.autoflowbilling.infrastructure.persistence.repository;

import com.autoflowbilling.infrastructure.persistence.entity.billing.BillingObligationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BillingObligationRepository extends JpaRepository<BillingObligationEntity, Long> {
    Optional<BillingObligationEntity> findByOrdemServicoId(Long ordemServicoId);
}
