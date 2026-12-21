package com.autoflowbilling.infrastructure.persistence.entity.integration;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "billing_inbox")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BillingInboxEntity {
    @Id @Column(name = "mensagem_id")
    private UUID mensagemId;
    @Column(name = "tipo_mensagem")
    private String tipoMensagem;
    @Column(name = "chave_idempotencia")
    private String chaveIdempotencia;
    @Column(name = "processado_em")
    private LocalDateTime processadoEm;
    @Column(name = "payload_json", columnDefinition = "text")
    private String payloadJson;
    @Column(name = "ultimo_erro")
    private String ultimoErro;
}
