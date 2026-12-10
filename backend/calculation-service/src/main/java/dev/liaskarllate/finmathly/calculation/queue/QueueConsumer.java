package dev.liaskarllate.finmathly.calculation.queue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import dev.liaskarllate.finmathly.calculation.index.IndexValueWriter;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshotWriter;
import dev.liaskarllate.finmathly.calculation.snapshot.SnapshotFormat;

@Component
class QueueConsumer {

    private static final Logger LOG = LoggerFactory.getLogger(QueueConsumer.class);

    private final MessageReceiver queue;
    private final SnapshotFormat format;
    private final SecuritySnapshotWriter securitySnapshots;
    private final IndexValueWriter indexValues;

    QueueConsumer(MessageReceiver queue, SnapshotFormat format, SecuritySnapshotWriter securitySnapshots, IndexValueWriter indexValues) {
        this.queue = queue;
        this.format = format;
        this.securitySnapshots = securitySnapshots;
        this.indexValues = indexValues;
    }

    /**
     * Receives the messages that the queue hands over now, stores the
     * snapshot of each one and deletes it from the queue. A message that
     * fails stays in the queue, and the round goes on with the others.
     */
    void round() {
        for (ReceivedMessage message : queue.receive()) {
            try {
                store(message.body());
                queue.delete(message);
            } catch (RuntimeException failure) {
                // The queue delivers the message again, and moves it to its dead-letter queue if it keeps failing.
                LOG.warn("A message of the queue failed and stays in it: {}", failure.toString());
            }
        }
    }

    private void store(String snapshotJson) {
        if (format.isSecuritySnapshot(snapshotJson)) {
            securitySnapshots.saveIfNewer(format.readSecuritySnapshot(snapshotJson));
        } else {
            indexValues.saveIfNewer(format.readIndexValue(snapshotJson));
        }
    }
}
