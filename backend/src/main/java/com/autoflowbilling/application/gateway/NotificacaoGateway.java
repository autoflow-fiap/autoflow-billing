package com.autoflowbilling.application.gateway;

import com.autoflowbilling.application.input.notificacao.MensagemNotificacao;

public interface NotificacaoGateway {
    void enviar(MensagemNotificacao mensagem);
}
