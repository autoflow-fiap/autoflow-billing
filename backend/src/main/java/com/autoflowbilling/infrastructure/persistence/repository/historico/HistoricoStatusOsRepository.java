package com.autoflowbilling.infrastructure.persistence.repository.historico;

import com.autoflowbilling.infrastructure.persistence.entity.ordemservico.HistoricoStatusOsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoricoStatusOsRepository extends JpaRepository<HistoricoStatusOsEntity, Long> {

    List<HistoricoStatusOsEntity> findByOrdemServicoIdOrderByRegistradoEmAsc(Long ordemServicoId);

    List<HistoricoStatusOsEntity> findByNumeroOsOrderByRegistradoEmAsc(String numeroOs);
}
