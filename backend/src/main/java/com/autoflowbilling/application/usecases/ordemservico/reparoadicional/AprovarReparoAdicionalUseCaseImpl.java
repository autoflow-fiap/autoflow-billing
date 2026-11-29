package com.autoflowbilling.application.usecases.ordemservico.reparoadicional;

import com.autoflowbilling.application.gateway.OrdemServicoGateway;
import com.autoflowbilling.application.gateway.ReparoAdicionalGateway;
import com.autoflowbilling.application.port.in.ordemservico.reparoadicional.AprovarReparoAdicionalUseCase;
import com.autoflowbilling.application.transaction.TransactionalUseCase;
import com.autoflowbilling.domain.ordemservico.ItemNecessario;
import com.autoflowbilling.domain.ordemservico.OrdemServico;
import com.autoflowbilling.domain.ordemservico.ServicoSolicitado;
import com.autoflowbilling.domain.ordemservico.SituacaoEstoque;
import com.autoflowbilling.domain.ordemservico.reparoadicional.ReparoAdicional;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.Clock;
import java.time.LocalDateTime;

import java.util.List;


public class AprovarReparoAdicionalUseCaseImpl implements AprovarReparoAdicionalUseCase {

    private final ReparoAdicionalGateway reparoAdicionalGateway;
    private final OrdemServicoGateway ordemServicoGateway;
    private final Clock clock;

    @Autowired
    public AprovarReparoAdicionalUseCaseImpl(ReparoAdicionalGateway reparoAdicionalGateway,
                                             OrdemServicoGateway ordemServicoGateway, Clock clock) {
        this.reparoAdicionalGateway = reparoAdicionalGateway;
        this.ordemServicoGateway = ordemServicoGateway;
        this.clock = clock;
    }

    public AprovarReparoAdicionalUseCaseImpl(ReparoAdicionalGateway reparoAdicionalGateway,
                                             OrdemServicoGateway ordemServicoGateway) {
        this(reparoAdicionalGateway, ordemServicoGateway, Clock.systemUTC());
    }

    @TransactionalUseCase
    @Override
    public OrdemServico execute(Long reparoAdicionalId) {
        ReparoAdicional reparo = reparoAdicionalGateway.findByIdForUpdate(reparoAdicionalId)
                .orElseThrow(() -> new IllegalArgumentException("Reparo adicional não encontrado."));

        OrdemServico ordemServico = ordemServicoGateway.findByNumeroOsForUpdate(reparo.getNumeroOs())
                .orElseThrow(() -> new IllegalArgumentException("Ordem de serviço não encontrada."));

        reparo.aprovar(LocalDateTime.now(clock));

        List<ServicoSolicitado> servicosParaOs = reparo.getServicos().stream()
                .map(servico -> copiarServico(servico, ordemServico))
                .toList();
        ordemServico.adicionarServicosSolicitados(servicosParaOs);

        reparoAdicionalGateway.save(reparo);
        return ordemServicoGateway.save(ordemServico);
    }

    private ServicoSolicitado copiarServico(
            ServicoSolicitado origem,
            OrdemServico ordemServico
    ) {
        ServicoSolicitado copia = new ServicoSolicitado();
        copia.setServicoId(origem.getServicoId());
        copia.setNome(origem.getNome());
        copia.setValor(origem.getValor());
        copia.setStatus(origem.getStatus());
        copia.registrarItensNecessarios(origem.getItensNecessarios().stream()
                .map(this::copiarItem)
                .toList());
        return copia;
    }

    private ItemNecessario copiarItem(ItemNecessario origem) {
        return ItemNecessario.criar(
                origem.getPecaInsumoId(),
                origem.getNome(),
                origem.getTipo(),
                origem.getValorUnitario(),
                origem.getQuantidade(),
                origem.getStatus(),
                new SituacaoEstoque(
                        origem.getQuantidadeDisponivel(),
                        origem.getMotivoPendencia()
                )
        );
    }
}
