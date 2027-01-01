package com.autoflowbilling.infrastructure.messaging;

import com.autoflowbilling.application.service.BillingInboxService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;

import java.util.UUID;

@Component
public class BillingInboxConsumer {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(BillingInboxConsumer.class);
    private final SqsClient sqsClient;
    private final BillingInboxService inboxService;
    private final ObjectMapper objectMapper;
    private final boolean enabled;
    private final String billingCommandsUrl;

    public BillingInboxConsumer(SqsClient sqsClient, BillingInboxService inboxService,
                                ObjectMapper objectMapper,
                                @Value("${app.sqs.consumer.enabled:false}") boolean enabled,
                                @Value("${app.sqs.billing-commands-url:}") String billingCommandsUrl) {
        this.sqsClient = sqsClient;
        this.inboxService = inboxService;
        this.objectMapper = objectMapper;
        this.enabled = enabled;
        this.billingCommandsUrl = billingCommandsUrl;
    }

    @Scheduled(fixedDelayString = "${app.sqs.poll-delay-ms:1000}")
    public void consume() {
        if (!enabled || billingCommandsUrl.isBlank()) return;
        var response = sqsClient.receiveMessage(ReceiveMessageRequest.builder()
                .queueUrl(billingCommandsUrl).maxNumberOfMessages(10)
                .waitTimeSeconds(5).build());
        for (var message : response.messages()) {
            try {
                var envelope = objectMapper.readTree(message.body());
                String rawId = envelope.path("idMensagem").asText(envelope.path("mensagemId").asText(""));
                String type = envelope.path("tipoMensagem").asText("");
                if (rawId.isBlank() || type.isBlank()) {
                    log.error("Mensagem sem mensagemId/tipoMensagem; mantida para a DLQ");
                    continue;
                }
                UUID messageId = UUID.fromString(rawId);
                String idem = envelope.path("chaveIdempotencia").asText(messageId.toString());
                if (inboxService.process(messageId, type, idem, message.body())) {
                    sqsClient.deleteMessage(DeleteMessageRequest.builder()
                            .queueUrl(billingCommandsUrl).receiptHandle(message.receiptHandle()).build());
                }
            } catch (Exception exception) {
                // Sem delete: a mensagem volta à fila e, esgotados os recebimentos, vai para a DLQ.
                log.error("Falha ao processar comando SQS; mensagem mantida para retry/DLQ", exception);
            }
        }
    }
}
