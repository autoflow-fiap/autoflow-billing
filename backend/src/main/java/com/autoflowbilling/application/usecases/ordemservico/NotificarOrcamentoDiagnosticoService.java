package com.autoflowbilling.application.usecases.ordemservico;

import com.autoflowbilling.application.gateway.OrcamentoNotificacaoGateway;
import com.autoflowbilling.application.input.notificacao.OrcamentoNotificacao;
import com.autoflowbilling.application.output.orcamento.OrcamentoPublicacao;
import com.autoflowbilling.domain.orcamento.Orcamento;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NotificarOrcamentoDiagnosticoService {

    private final OrcamentoNotificacaoGateway notificacaoGateway;

    public NotificarOrcamentoDiagnosticoService(OrcamentoNotificacaoGateway notificacaoGateway) {
        this.notificacaoGateway = notificacaoGateway;
    }

    public void tentarNotificar(Orcamento orcamento, OrcamentoPublicacao publicacao) {
        try {
            var cliente = orcamento.getCliente();
            notificacaoGateway.notificar(new OrcamentoNotificacao(
                    orcamento.getId(), orcamento.getTipo(), orcamento.getNumeroOs(),
                    cliente.getNome(), cliente.getEmail(), publicacao.urlPdf(), publicacao.urlDecisao()));
        } catch (Exception exception) {
            log.error("Falha ao notificar cliente sobre orçamento da ordem de serviço", exception);
        }
    }
}
