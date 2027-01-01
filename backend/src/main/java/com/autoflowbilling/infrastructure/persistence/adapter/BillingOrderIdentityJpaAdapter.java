package com.autoflowbilling.infrastructure.persistence.adapter;

import com.autoflowbilling.application.port.out.BillingOrderIdentityPort;
import com.autoflowbilling.domain.orcamento.BillingOrderIdentity;
import com.autoflowbilling.infrastructure.persistence.entity.orcamento.BillingOrderIdentityEntity;
import com.autoflowbilling.infrastructure.persistence.repository.BillingOrderIdentityRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class BillingOrderIdentityJpaAdapter implements BillingOrderIdentityPort {
    private final BillingOrderIdentityRepository repository;

    @PersistenceContext
    private EntityManager entityManager;

    public BillingOrderIdentityJpaAdapter(BillingOrderIdentityRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public BillingOrderIdentity getOrCreate(UUID osId, UUID filialId) {
        entityManager.createNativeQuery("""
                insert into billing_order_identity (os_id, filial_id)
                values (:osId, :filialId)
                on conflict (os_id) do nothing
                """)
                .setParameter("osId", osId)
                .setParameter("filialId", filialId)
                .executeUpdate();
        return repository.findByOsId(osId).map(BillingOrderIdentityJpaAdapter::toDomain)
                .orElseThrow(() -> new IllegalStateException("Identidade da OS não pôde ser persistida"));
    }

    private static BillingOrderIdentity toDomain(BillingOrderIdentityEntity entity) {
        return new BillingOrderIdentity(entity.getId(), entity.getOsId(), entity.getFilialId());
    }
}
