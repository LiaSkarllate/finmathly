package dev.liaskarllate.finmathly.registry.outbox;

import java.util.List;

/** A table whose rows hold messages until the relay publishes them. */
public interface Outbox {

    /**
     * Reads the oldest rows that wait for publication and holds them until
     * the transaction ends. It skips the rows that another relay holds, so
     * that the relays split the pending rows among themselves.
     *
     * @param batch the most rows to read
     */
    List<? extends OutboxRow> findPendingToPublish(int batch);
}
