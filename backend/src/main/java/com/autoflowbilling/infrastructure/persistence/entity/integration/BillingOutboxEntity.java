package com.autoflowbilling.infrastructure.persistence.entity.integration;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "billing_outbox")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BillingOutboxEntity {
    @Id @Column(name = "mensagem_id")
    private UUID mensagemId;
    @Column(name = "destino_fila")
    private String destinoFila;
    @Column(name = "tipo_mensagem")
    private String tipoMensagem;
    @Column(name = "chave_idempotencia")
    private String chaveIdempotencia;
    @Column(name = "payload_json", columnDefinition = "text")
    private String payloadJson;
    @Column(name = "criado_em")
    private LocalDateTime criadoEm;
    @Column(name = "enviado_em")
    private LocalDateTime enviadoEm;
    @Column(name = "proximo_envio_em")
    private LocalDateTime proximoEnvioEm;
    @Column(name = "quantidade_tentativas")
    private Integer quantidadeTentativas;
    @Column(name = "ultimo_erro")
    private String ultimoErro;
    @Column(name = "quarentena_em")
    private LocalDateTime quarentenaEm;
}
