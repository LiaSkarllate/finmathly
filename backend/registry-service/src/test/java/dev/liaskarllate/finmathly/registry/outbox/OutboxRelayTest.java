package dev.liaskarllate.finmathly.registry.outbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class OutboxRelayTest {

    private static final Clock NOON = Clock.fixed(Instant.parse("2026-03-02T12:00:00Z"), ZoneOffset.UTC);

    private static final class Row implements OutboxRow {

        private final String snapshot;
        private Instant publishedAt;

        private Row(String snapshot) {
            this.snapshot = snapshot;
        }

        @Override
        public String getSnapshot() {
            return snapshot;
        }

        @Override
        public void markPublished(Instant publishedAt) {
            this.publishedAt = publishedAt;
        }
    }

    private final Row security = new Row("{\"securityId\":\"a\"}");
    private final Row firstValue = new Row("{\"indexId\":\"b\",\"referenceDate\":\"2026-03-01\"}");
    private final Row secondValue = new Row("{\"indexId\":\"b\",\"referenceDate\":\"2026-04-01\"}");
    private final List<Outbox> outboxes = List.of(batch -> List.of(security), batch -> List.of(firstValue, secondValue));
    private final List<String> published = new ArrayList<>();

    @Test
    void aRoundPublishesThePendingRowsOfEachOutboxAndMarksThem() {
        new OutboxRelay(outboxes, published::add, NOON, 50).round();

        assertThat(published).containsExactly(security.snapshot, firstValue.snapshot, secondValue.snapshot);
        assertThat(List.of(security, firstValue, secondValue)).allSatisfy(row -> assertThat(row.publishedAt).isEqualTo(NOON.instant()));
    }

    @Test
    void aRoundAsksEachOutboxForOneBatch() {
        List<Integer> batches = new ArrayList<>();
        Outbox outbox = batch -> {
            batches.add(batch);
            return List.of();
        };

        new OutboxRelay(List.of(outbox, outbox), published::add, NOON, 50).round();

        assertThat(batches).containsExactly(50, 50);
    }

    @Test
    void aPublicationThatFailsEndsTheRoundAndLeavesItsRowPending() {
        MessagePublisher failsAtTheSecondMessage = body -> {
            if (published.size() == 1) {
                throw new IllegalStateException("The queue does not answer.");
            }
            published.add(body);
        };

        assertThatThrownBy(() -> new OutboxRelay(outboxes, failsAtTheSecondMessage, NOON, 50).round())
                .isInstanceOf(IllegalStateException.class);

        assertThat(published).containsExactly(security.snapshot);
        assertThat(firstValue.publishedAt).isNull();
        assertThat(secondValue.publishedAt).isNull();
    }
}
