package dev.liaskarllate.finmathly.registry.outbox;

import java.time.Instant;

/** A message that waits in an outbox: the snapshot of one version of a record. */
public interface OutboxRow {

    String getSnapshot();

    void markPublished(Instant publishedAt);
}
