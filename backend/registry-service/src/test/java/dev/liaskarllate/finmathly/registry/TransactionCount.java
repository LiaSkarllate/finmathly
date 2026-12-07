package dev.liaskarllate.finmathly.registry;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;

import jakarta.persistence.EntityManagerFactory;

/** Counts the transactions that the service ends, so that a test can check that a call of the API uses one (README 4.7.1). */
public final class TransactionCount {

    private final Statistics statistics;
    private long counted;

    public TransactionCount(EntityManagerFactory factory) {
        this.statistics = factory.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        this.counted = statistics.getTransactionCount();
    }

    /** Returns how many transactions ended since the last count, or since this counter was made. */
    public long sinceTheLastCount() {
        long now = statistics.getTransactionCount();
        long sinceTheLastCount = now - counted;
        counted = now;
        return sinceTheLastCount;
    }
}
