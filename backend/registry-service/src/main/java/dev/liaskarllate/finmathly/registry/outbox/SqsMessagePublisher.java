package dev.liaskarllate.finmathly.registry.outbox;

import software.amazon.awssdk.services.sqs.SqsClient;

/** Publishes a message to the SQS queue of the snapshots. It is the only class that sends anything to SQS. */
class SqsMessagePublisher implements MessagePublisher {

    private final SqsClient sqs;
    private final String queueUrl;

    SqsMessagePublisher(SqsClient sqs, String queueUrl) {
        this.sqs = sqs;
        this.queueUrl = queueUrl;
    }

    @Override
    public void publish(String body) {
        sqs.sendMessage(request -> request.queueUrl(queueUrl).messageBody(body));
    }
}
