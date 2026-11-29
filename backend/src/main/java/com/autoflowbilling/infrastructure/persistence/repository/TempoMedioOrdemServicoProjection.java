package com.autoflowbilling.infrastructure.persistence.repository;

public interface TempoMedioOrdemServicoProjection {
    Long getQuantidadeOrdensFinalizadas();

    Double getTempoMedioSegundos();
}
