@Slf4j
@Service
public class SqsConsumer {

    @Value("${aws.sqs.endpoint}")
    private String endpoint;

    @Value("${aws.sqs.queue.name}")
    private String queueName;

    private final SqsClient sqsClient;

    @Scheduled(fixedDelay = 5000)
    public void consumir() {
        String queueUrl = endpoint + "/000000000000/" + queueName;

        ReceiveMessageResponse response = sqsClient.receiveMessage(
                ReceiveMessageRequest.builder()
                        .queueUrl(queueUrl)
                        .maxNumberOfMessages(10)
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
}
