package dev.liaskarllate.finmathly.calculation.queue;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import dev.liaskarllate.finmathly.calculation.index.IndexValueReader;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshotReader;
import dev.liaskarllate.finmathly.calculation.snapshot.SnapshotExamples;
import dev.liaskarllate.finmathly.calculation.snapshot.SnapshotFormat;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.QueueAttributeName;

@SpringBootTest
class QueueConsumerIT {

    private static final String SECURITY_ID_OF_THE_EXAMPLE = "0192f4a1-7c3e-7b2a-9d41-5e8f2c6a1b03";
    private static final String INDEX_ID_OF_THE_EXAMPLE = "0192f4a0-3b1d-7e5c-8a27-4d6f9e1c2b84";
    private static final LocalDate APRIL = LocalDate.of(2026, 4, 1);

    @Autowired
    private QueueConsumer consumer;

    @Autowired
    private SqsClient sqs;

    @Value("${finmathly.sqs.queue-url}")
    private String queueUrl;

    @Autowired
    private SnapshotFormat format;

    @Autowired
    private SecuritySnapshotReader securitySnapshots;

    @Autowired
    private IndexValueReader indexValues;

    // Each test writes a security and an index of its own, so the tables need no emptying.
    private final UUID securityId = UUID.randomUUID();
    private final UUID indexId = UUID.randomUUID();

    @BeforeEach
    void emptyTheQueueOfTheTests() {
        sqs.createQueue(queue -> queue.queueName(queueUrl.substring(queueUrl.lastIndexOf('/') + 1)));
        sqs.purgeQueue(queue -> queue.queueUrl(queueUrl));
    }

    private String securitySnapshot(int version, String name) {
        return SnapshotExamples.securitySnapshot()
                .replace(SECURITY_ID_OF_THE_EXAMPLE, securityId.toString())
                .replace("\"version\": 1", "\"version\": " + version)
                .replace("NTN-B May 2031", name);
    }

    private String indexValueSnapshot() {
        return SnapshotExamples.indexValueSnapshot().replace(INDEX_ID_OF_THE_EXAMPLE, indexId.toString());
    }

    private void publish(String body) {
        sqs.sendMessage(message -> message.queueUrl(queueUrl).messageBody(body));
    }

    private int messages(QueueAttributeName state) {
        Map<QueueAttributeName, String> attributes = sqs.getQueueAttributes(queue -> queue.queueUrl(queueUrl).attributeNames(state)).attributes();
        return Integer.parseInt(attributes.get(state));
    }

    // One round takes what one call to the queue gives, which may be fewer messages than the queue holds.
    private void consumeEveryMessage() {
        for (int round = 0; round < 10 && messages(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES) > 0; round++) {
            consumer.round();
        }
    }

    @Test
    void storesTheSnapshotsOfBothKindsThatTheQueueDeliversAndDeletesTheirMessages() {
        publish(securitySnapshot(1, "NTN-B May 2031"));
        publish(indexValueSnapshot());

        consumeEveryMessage();

        assertThat(securitySnapshots.find(securityId)).contains(format.readSecuritySnapshot(securitySnapshot(1, "NTN-B May 2031")));
        assertThat(indexValues.findBetween(indexId, APRIL, APRIL.plusDays(1))).containsExactly(format.readIndexValue(indexValueSnapshot()));
        assertThat(messages(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES)).isZero();
        assertThat(messages(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES_NOT_VISIBLE)).isZero();
    }

    @Test
    void anOlderVersionDeliveredAfterANewerOneLeavesTheNewerOne() {
        publish(securitySnapshot(2, "Second name"));
        consumeEveryMessage();

        publish(securitySnapshot(1, "First name"));
        consumeEveryMessage();

        assertThat(securitySnapshots.find(securityId)).contains(format.readSecuritySnapshot(securitySnapshot(2, "Second name")));
        assertThat(messages(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES_NOT_VISIBLE)).isZero();
    }

    @Test
    void aMessageThatIsNoSnapshotStaysInTheQueueForAnotherDelivery() {
        publish("not a snapshot");
        publish(securitySnapshot(1, "NTN-B May 2031"));

        consumeEveryMessage();

        assertThat(securitySnapshots.find(securityId)).isPresent();
        assertThat(messages(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES)).isZero();
        assertThat(messages(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES_NOT_VISIBLE)).isEqualTo(1);
    }
}
