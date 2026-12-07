package dev.liaskarllate.finmathly.calculation.queue;

import java.time.Duration;
import java.util.List;

import software.amazon.awssdk.services.sqs.SqsClient;

/** Receives the messages of the SQS queue of the snapshots. It is the only class that receives anything from SQS. */
class SqsMessageReceiver implements MessageReceiver {

    // The most messages that SQS hands over in one call.
    private static final int MOST_MESSAGES_OF_A_CALL = 10;

    private final SqsClient sqs;
    private final String queueUrl;
    private final int waitTimeSeconds;

    /** @param waitTime how long a call waits for a message when the queue is empty, up to the 20 seconds that SQS allows */
    SqsMessageReceiver(SqsClient sqs, String queueUrl, Duration waitTime) {
        this.sqs = sqs;
        this.queueUrl = queueUrl;
        this.waitTimeSeconds = Math.toIntExact(waitTime.toSeconds());
    }

    @Override
    public List<ReceivedMessage> receive() {
        return sqs.receiveMessage(request -> request.queueUrl(queueUrl).maxNumberOfMessages(MOST_MESSAGES_OF_A_CALL).waitTimeSeconds(waitTimeSeconds))
                .messages().stream()
                .map(message -> new ReceivedMessage(message.body(), message.receiptHandle()))
                .toList();
    }

    @Override
    public void delete(ReceivedMessage message) {
        sqs.deleteMessage(request -> request.queueUrl(queueUrl).receiptHandle(message.receipt()));
    }
}
