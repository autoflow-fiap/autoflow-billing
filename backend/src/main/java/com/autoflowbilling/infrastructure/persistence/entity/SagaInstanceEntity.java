package com.autoflowbilling.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "saga_instance")
public class SagaInstanceEntity {
    @Id
    private UUID id;

    @Column(name = "saga_type", nullable = false)
    private String sagaType;

    @Column(name = "correlation_id", nullable = false)
    private String correlationId;

    @Column(nullable = false)
    private String status;

    @Column(name = "current_step")
    private String currentStep;

    @Column(name = "business_reference")
    private String businessReference;

    @Column(name = "failure_reason")
    private String failureReason;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected SagaInstanceEntity() {}

    public SagaInstanceEntity(UUID id, String sagaType, String correlationId, String status,
                              String currentStep, String businessReference) {
        this.id = id;
        this.sagaType = sagaType;
        this.correlationId = correlationId;
        this.status = status;
        this.currentStep = currentStep;
        this.businessReference = businessReference;
        OffsetDateTime now = OffsetDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() { return id; }
    public String getSagaType() { return sagaType; }
    public String getCorrelationId() { return correlationId; }
    public String getStatus() { return status; }
    public String getCurrentStep() { return currentStep; }
    public String getBusinessReference() { return businessReference; }
    public String getFailureReason() { return failureReason; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
}
