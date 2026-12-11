package dev.liaskarllate.finmathly.calculation.queue;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.calculation.index.IndexValue;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshot;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshotWriter;
import dev.liaskarllate.finmathly.calculation.snapshot.SnapshotExamples;
import dev.liaskarllate.finmathly.calculation.snapshot.SnapshotLayout;

class QueueConsumerTest {

    private static final ReceivedMessage SECURITY = new ReceivedMessage(SnapshotExamples.securitySnapshot(), "receipt of the security");
    private static final ReceivedMessage INDEX_VALUE = new ReceivedMessage(SnapshotExamples.indexValueSnapshot(), "receipt of the index value");
    private static final ReceivedMessage NO_SNAPSHOT = new ReceivedMessage("not a snapshot", "receipt of no snapshot");

    private final SnapshotLayout layout = new SnapshotLayout();
    private final List<SecuritySnapshot> storedSecuritySnapshots = new ArrayList<>();
    private final List<IndexValue> storedIndexValues = new ArrayList<>();
    private final InMemoryQueue queue = new InMemoryQueue();

    private QueueConsumer consumerWritingTo(SecuritySnapshotWriter securitySnapshots) {
        return new QueueConsumer(queue, layout, securitySnapshots, storedIndexValues::add);
    }

    private QueueConsumer consumer() {
        return consumerWritingTo(storedSecuritySnapshots::add);
    }

    @Test
    void storesTheSecuritySnapshotOfAMessageAndDeletesTheMessage() {
        queue.delivers(SECURITY);

        consumer().round();

        assertThat(storedSecuritySnapshots).containsExactly(layout.readSecuritySnapshot(SECURITY.body()));
        assertThat(storedIndexValues).isEmpty();
        assertThat(queue.deleted).containsExactly(SECURITY);
    }

    @Test
    void storesTheIndexValueOfAMessageAndDeletesTheMessage() {
        queue.delivers(INDEX_VALUE);

        consumer().round();

        assertThat(storedIndexValues).containsExactly(layout.readIndexValue(INDEX_VALUE.body()));
        assertThat(storedSecuritySnapshots).isEmpty();
        assertThat(queue.deleted).containsExactly(INDEX_VALUE);
    }

    @Test
    void aMessageThatIsNoSnapshotStaysInTheQueueAndTheOthersAreStored() {
        queue.delivers(NO_SNAPSHOT, SECURITY, INDEX_VALUE);

        consumer().round();

        assertThat(storedSecuritySnapshots).hasSize(1);
        assertThat(storedIndexValues).hasSize(1);
        assertThat(queue.deleted).containsExactly(SECURITY, INDEX_VALUE);
    }

    @Test
    void aSnapshotWithoutAFieldThatEverySecurityHasStaysInTheQueueAndIsNotStored() {
        ReceivedMessage withoutItsCode = new ReceivedMessage(SnapshotExamples.securitySnapshot().replace("\"code\": \"NTN-B-150531\",", ""),
                "receipt of the security without its code");
        queue.delivers(withoutItsCode, INDEX_VALUE);

        consumer().round();

        assertThat(storedSecuritySnapshots).isEmpty();
        assertThat(queue.deleted).containsExactly(INDEX_VALUE);
    }

    @Test
    void aMessageWhoseSnapshotCouldNotBeWrittenStaysInTheQueue() {
        queue.delivers(SECURITY, INDEX_VALUE);

        consumerWritingTo(snapshot -> {
            throw new IllegalStateException("The storage is out of reach.");
        }).round();

        assertThat(queue.deleted).containsExactly(INDEX_VALUE);
    }

    @Test
    void aRoundWithNoMessageStoresNothing() {
        consumer().round();

        assertThat(storedSecuritySnapshots).isEmpty();
        assertThat(storedIndexValues).isEmpty();
        assertThat(queue.deleted).isEmpty();
    }

    private static final class InMemoryQueue implements MessageReceiver {

        private List<ReceivedMessage> waiting = List.of();
        private final List<ReceivedMessage> deleted = new ArrayList<>();

        void delivers(ReceivedMessage... messages) {
            waiting = List.of(messages);
        }

        @Override
        public List<ReceivedMessage> receive() {
            return waiting;
        }

        @Override
        public void delete(ReceivedMessage message) {
            deleted.add(message);
        }
    }
}
