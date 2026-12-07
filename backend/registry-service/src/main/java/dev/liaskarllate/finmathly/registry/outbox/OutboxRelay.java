package dev.liaskarllate.finmathly.registry.outbox;

import java.time.Clock;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxRelay {

    private final List<Outbox> outboxes;
    private final MessagePublisher publisher;
    private final Clock clock;
    private final int batchSize;

    OutboxRelay(List<Outbox> outboxes, MessagePublisher publisher, Clock clock,
            @Value("${finmathly.outbox.batch-size}") int batchSize) {
        this.outboxes = outboxes;
        this.publisher = publisher;
        this.clock = clock;
        this.batchSize = batchSize;
    }

    /**
     * Runs one round: in one transaction, publishes a batch of the pending
     * rows of each outbox, the oldest first, and marks each as published. If
     * a publication fails, the round is undone, so its rows stay pending for
     * a later round, and those already sent are sent again. The calculation
     * service tolerates a repeated message through the version of the
     * snapshot.
     */
    @Transactional
    public void round() {
        for (Outbox outbox : outboxes) {
            for (OutboxRow row : outbox.findPendingToPublish(batchSize)) {
                publisher.publish(row.getSnapshot());
                row.markPublished(clock.instant());
            }
        }
    }
}
