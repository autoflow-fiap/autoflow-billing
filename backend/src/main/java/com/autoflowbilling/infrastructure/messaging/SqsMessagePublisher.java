package com.autoflowbilling.infrastructure.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

@Component
public class SqsMessagePublisher {
    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper;

    public SqsMessagePublisher(SqsClient sqsClient, ObjectMapper objectMapper) {
        this.sqsClient = sqsClient;
        this.objectMapper = objectMapper;
    }

    public void publish(String queueUrl, SagaMessage message) {
        try {
            sqsClient.sendMessage(SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(objectMapper.writeValueAsString(message))
                    .build());
        } catch (Exception exception) {
            throw new IllegalStateException("Falha ao publicar mensagem SQS", exception);
        }
    }
}
