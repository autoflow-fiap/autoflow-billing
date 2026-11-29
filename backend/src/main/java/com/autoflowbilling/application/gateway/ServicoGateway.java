package com.autoflowbilling.application.gateway;

import com.autoflowbilling.application.input.servico.PageInput;
import com.autoflowbilling.application.output.servico.PageOutput;
import com.autoflowbilling.domain.servico.Servico;

import java.util.Optional;

public interface ServicoGateway {

    Servico save(Servico servico);

    Servico update(Servico servico);

    Optional<Servico> findById(Long id);

    boolean existsByNomeIgnoreCase(String nome);

    PageOutput<Servico> findAllByAtivoTrue(PageInput page);

    void inativar(Long id);

}
