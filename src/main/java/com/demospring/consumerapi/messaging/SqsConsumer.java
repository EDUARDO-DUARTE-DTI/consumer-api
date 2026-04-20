package com.demospring.consumerapi.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.demospring.consumerapi.config.AwsProperties;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;

@Slf4j
@Service
@RequiredArgsConstructor
public class SqsConsumer {

    private static final String LOCALSTACK_ACCOUNT = "000000000000";

    private final SqsClient sqsClient;
    private final AwsProperties awsProperties;

    @Scheduled(fixedDelay = 5000)
    public void consumir() {
        String queueUrl = buildQueueUrl();

        var response = sqsClient.receiveMessage(
                ReceiveMessageRequest.builder()
                        .queueUrl(queueUrl)
                        .maxNumberOfMessages(10)
                        .waitTimeSeconds(2)
                        .build()
        );

        response.messages().forEach(msg -> {
            log.info("Mensagem recebida da fila: {}", msg.body());
            sqsClient.deleteMessage(DeleteMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .receiptHandle(msg.receiptHandle())
                    .build());
        });
    }

    private String buildQueueUrl() {
        String endpoint = awsProperties.getSqs().getEndpoint();
        String normalizedEndpoint = endpoint.endsWith("/") ? endpoint.substring(0, endpoint.length() - 1) : endpoint;
        return normalizedEndpoint + "/" + LOCALSTACK_ACCOUNT + "/" + awsProperties.getSqs().getQueueName();
    }
}

