package dev.liaskarllate.finmathly.registry.index;

import java.time.Instant;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import dev.liaskarllate.finmathly.registry.audit.AuditedEntity;
import dev.liaskarllate.finmathly.registry.outbox.OutboxRow;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * One version of an index value, with its index value snapshot. It is also a
 * row of the outbox: it waits for publication while publishedAt is empty.
 */
@Entity
@Table(name = "index_value_history")
public class IndexValueHistory extends AuditedEntity implements OutboxRow {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "index_value_id", updatable = false)
    private IndexValue indexValue;

    @Column(updatable = false)
    private int version;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(updatable = false)
    private String snapshot;

    private Instant publishedAt;

    protected IndexValueHistory() {
    }

    public IndexValueHistory(IndexValue indexValue, String snapshot) {
        this.indexValue = indexValue;
        this.version = indexValue.getVersion();
        this.snapshot = snapshot;
    }

    @Override
    public void markPublished(Instant publishedAt) {
        this.publishedAt = publishedAt;
    }

    public IndexValue getIndexValue() {
        return indexValue;
    }

    public int getVersion() {
        return version;
    }

    @Override
    public String getSnapshot() {
        return snapshot;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }
}
