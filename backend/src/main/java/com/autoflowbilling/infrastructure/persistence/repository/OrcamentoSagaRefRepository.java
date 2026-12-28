package com.autoflowbilling.infrastructure.persistence.repository;

import com.autoflowbilling.infrastructure.persistence.entity.orcamento.OrcamentoSagaRefEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrcamentoSagaRefRepository extends JpaRepository<OrcamentoSagaRefEntity, Long> {
    Optional<OrcamentoSagaRefEntity> findByAdditionalRequestId(String additionalRequestId);
}
