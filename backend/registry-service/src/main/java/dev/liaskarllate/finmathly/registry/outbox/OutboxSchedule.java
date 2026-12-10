package dev.liaskarllate.finmathly.registry.outbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "finmathly.outbox.relay-enabled", havingValue = "true")
class OutboxSchedule {

    private static final Logger LOG = LoggerFactory.getLogger(OutboxSchedule.class);

    private final OutboxRelay relay;

    OutboxSchedule(OutboxRelay relay) {
        this.relay = relay;
    }

    @Scheduled(fixedDelayString = "${finmathly.outbox.round-delay}")
    void repeatTheRound() {
        try {
            relay.round();
        } catch (RuntimeException failure) {
            // A round that fails changes nothing, and the next one tries again, so one line of log is enough.
            LOG.warn("A round of the outbox relay failed, and its rows stay pending: {}", failure.toString());
        }
    }
}
