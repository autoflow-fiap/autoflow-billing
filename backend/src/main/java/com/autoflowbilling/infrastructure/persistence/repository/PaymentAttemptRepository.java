package com.autoflowbilling.infrastructure.persistence.repository;

import com.autoflowbilling.infrastructure.persistence.entity.billing.PaymentAttemptEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentAttemptRepository extends JpaRepository<PaymentAttemptEntity, Long> {
    Optional<PaymentAttemptEntity> findByObligationIdAndAttemptKey(Long obligationId, String attemptKey);

    java.util.List<PaymentAttemptEntity> findByObligationId(Long obligationId);
}
