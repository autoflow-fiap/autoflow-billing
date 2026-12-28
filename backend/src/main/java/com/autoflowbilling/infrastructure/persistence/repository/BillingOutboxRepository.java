package com.autoflowbilling.infrastructure.persistence.repository;

import com.autoflowbilling.infrastructure.persistence.entity.integration.BillingOutboxEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface BillingOutboxRepository extends JpaRepository<BillingOutboxEntity, UUID> {
    @Query(value = """
            select * from billing_outbox
            where enviado_em is null and quarentena_em is null
              and (proximo_envio_em is null or proximo_envio_em <= :now)
            order by criado_em
            limit :size
            for update skip locked
            """, nativeQuery = true)
    List<BillingOutboxEntity> claim(@Param("now") LocalDateTime now, @Param("size") int size);
}
