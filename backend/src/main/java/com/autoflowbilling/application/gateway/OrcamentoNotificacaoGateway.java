package com.autoflowbilling.application.gateway;

import com.autoflowbilling.application.input.notificacao.OrcamentoNotificacao;

public interface OrcamentoNotificacaoGateway {

    void notificar(OrcamentoNotificacao notificacao);
}
