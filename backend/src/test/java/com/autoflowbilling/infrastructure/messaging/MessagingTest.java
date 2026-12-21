package com.autoflowbilling.infrastructure.messaging;

import com.autoflowbilling.application.service.BillingInboxService;
import com.autoflowbilling.infrastructure.persistence.entity.integration.BillingOutboxEntity;
import com.autoflowbilling.infrastructure.persistence.repository.BillingOutboxRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageResponse;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;

class MessagingTest {
    @Test
    void inboxConsumerProcessesAndDeletesValidMessageAndSkipsInvalid() {
        SqsClient sqs = mock(SqsClient.class);
        BillingInboxService inbox = mock(BillingInboxService.class);
        when(sqs.receiveMessage(any(software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest.class)))
                .thenReturn(ReceiveMessageResponse.builder().messages(
                        Message.builder().body("{\"mensagemId\":\"" + UUID.randomUUID()
                                + "\",\"tipoMensagem\":\"test\",\"chaveIdempotencia\":\"idem\"}")
                                .receiptHandle("receipt").build(),
                        Message.builder().body("{\"tipoMensagem\":\"test\"}").receiptHandle("bad").build(),
                        Message.builder().body("{invalid").receiptHandle("invalid").build()
                ).build());
        when(inbox.process(any(), eq("test"), eq("idem"), anyString())).thenReturn(true);
        var consumer = new BillingInboxConsumer(sqs, inbox, new ObjectMapper(), true, "queue-url");

        consumer.consume();

        verify(sqs).deleteMessage(any(software.amazon.awssdk.services.sqs.model.DeleteMessageRequest.class));
    }

    @Test
    void inboxConsumerIsDisabledForMissingConfiguration() {
        SqsClient sqs = mock(SqsClient.class);
        var consumer = new BillingInboxConsumer(sqs, mock(BillingInboxService.class),
                new ObjectMapper(), false, "queue-url");
        consumer.consume();
        verifyNoInteractions(sqs);
    }

    @Test
    void outboxPublisherSendsAndHandlesMissingUrlAndProviderFailure() {
        BillingOutboxRepository repository = mock(BillingOutboxRepository.class);
        SqsClient sqs = mock(SqsClient.class);
        var clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
        var sent = BillingOutboxEntity.builder().payloadJson("{\"ok\":true}")
                .quantidadeTentativas(0).build();
        var missingUrl = BillingOutboxEntity.builder().payloadJson("{}")
                .quantidadeTentativas(9).build();
        var failed = BillingOutboxEntity.builder().payloadJson("{}").build();
        when(repository.claim(any(), eq(50))).thenReturn(List.of(sent, missingUrl, failed));
        doThrow(new IllegalStateException("provider")).when(sqs)
                .sendMessage(any(software.amazon.awssdk.services.sqs.model.SendMessageRequest.class));

        var publisher = new BillingOutboxPublisher(repository, sqs, clock, true, "events-url");
        publisher.publish();

        verify(sqs, times(3)).sendMessage(any(software.amazon.awssdk.services.sqs.model.SendMessageRequest.class));
    }

    @Test
    void outboxPublisherDisabledAndMissingUrlBranches() {
        BillingOutboxRepository repository = mock(BillingOutboxRepository.class);
        SqsClient sqs = mock(SqsClient.class);
        var clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
        new BillingOutboxPublisher(repository, sqs, clock, false, "").publish();
        verifyNoInteractions(repository, sqs);

        var message = BillingOutboxEntity.builder().quantidadeTentativas(0).build();
        when(repository.claim(any(), eq(50))).thenReturn(List.of(message));
        new BillingOutboxPublisher(repository, sqs, clock, true, "").publish();
        org.junit.jupiter.api.Assertions.assertEquals(1, message.getQuantidadeTentativas());
    }
}
