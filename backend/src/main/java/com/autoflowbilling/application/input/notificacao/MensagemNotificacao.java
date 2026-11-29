package com.autoflowbilling.application.input.notificacao;

public record MensagemNotificacao(
        String destinatario,
        String assunto,
        String corpo
) {
}
