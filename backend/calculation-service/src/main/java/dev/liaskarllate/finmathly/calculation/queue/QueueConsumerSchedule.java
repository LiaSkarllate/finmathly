package dev.liaskarllate.finmathly.calculation.queue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "finmathly.queue.consumer-enabled", havingValue = "true")
class QueueConsumerSchedule {

    private static final Logger LOG = LoggerFactory.getLogger(QueueConsumerSchedule.class);

    private final QueueConsumer consumer;

    QueueConsumerSchedule(QueueConsumer consumer) {
        this.consumer = consumer;
    }

    @Scheduled(fixedDelayString = "${finmathly.queue.round-delay}")
    void repeatTheRound() {
        try {
            consumer.round();
        } catch (RuntimeException failure) {
            // A round that fails took no message from the queue, and the next one tries again, so one line of log is enough.
            LOG.warn("A round of the queue consumer failed: {}", failure.toString());
        }
    }
}
