package com.autoflowbilling.infrastructure.messaging;

import com.autoflowbilling.infrastructure.persistence.entity.integration.BillingOutboxEntity;
import com.autoflowbilling.infrastructure.persistence.repository.BillingOutboxRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;

@Component
public class BillingOutboxPublisher {
    private final BillingOutboxRepository repository;
    private final SqsClient sqsClient;
    private final Clock clock;
    private final boolean enabled;
    private final String atendimentoEventsUrl;

    public BillingOutboxPublisher(BillingOutboxRepository repository,
                                  SqsClient sqsClient, Clock clock,
                                  @Value("${app.sqs.publisher.enabled:false}") boolean enabled,
                                  @Value("${app.sqs.atendimento-events-url:}") String atendimentoEventsUrl) {
        this.repository = repository;
        this.sqsClient = sqsClient;
        this.clock = clock;
        this.enabled = enabled;
        this.atendimentoEventsUrl = atendimentoEventsUrl;
    }

    @Scheduled(fixedDelayString = "${app.sqs.poll-delay-ms:1000}")
    @Transactional
    public void publish() {
        if (!enabled) return;
        LocalDateTime now = LocalDateTime.now(clock);
        for (BillingOutboxEntity message : repository.claim(now, 50)) {
            if (atendimentoEventsUrl.isBlank()) {
                registerFailure(message, now, "URL SQS não configurada");
                continue;
            }
            try {
                sqsClient.sendMessage(SendMessageRequest.builder()
                        .queueUrl(atendimentoEventsUrl)
                        .messageBody(message.getPayloadJson())
                        .build());
                message.setEnviadoEm(LocalDateTime.now(clock));
                message.setUltimoErro(null);
            } catch (RuntimeException exception) {
                registerFailure(message, now, exception.getClass().getSimpleName());
            }
        }
    }

    private void registerFailure(BillingOutboxEntity message, LocalDateTime now, String error) {
        int attempts = message.getQuantidadeTentativas() == null ? 1 : message.getQuantidadeTentativas() + 1;
        message.setQuantidadeTentativas(attempts);
        message.setUltimoErro(error);
        if (attempts >= 10) {
            message.setQuarentenaEm(now);
        } else {
            message.setProximoEnvioEm(now.plusSeconds(Math.min(900, 5L * (1L << Math.min(attempts - 1, 7)))));
        }
    }
}
