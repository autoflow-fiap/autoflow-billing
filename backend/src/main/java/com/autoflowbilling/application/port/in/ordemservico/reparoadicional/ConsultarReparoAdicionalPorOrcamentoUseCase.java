package com.autoflowbilling.application.port.in.ordemservico.reparoadicional;

import com.autoflowbilling.domain.ordemservico.reparoadicional.ReparoAdicional;

import java.util.Optional;

public interface ConsultarReparoAdicionalPorOrcamentoUseCase {
    Optional<ReparoAdicional> execute(Long orcamentoId);
}
