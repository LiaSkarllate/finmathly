package dev.liaskarllate.finmathly.registry.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import dev.liaskarllate.finmathly.registry.audit.AuditedEntity;
import dev.liaskarllate.finmathly.registry.outbox.OutboxRow;
import dev.liaskarllate.finmathly.registry.rule.BrokenRuleException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * One version of a security, with its security snapshot. It is also a
 * row of the outbox: it waits for publication while publishedAt is empty.
 */
@Entity
@Table(name = "security_history")
public class SecurityHistory extends AuditedEntity implements OutboxRow {

    // Below the 400 KB of an item of DynamoDB and the 1 MiB of a message of SQS.
    private static final int MOST_BYTES_OF_A_SNAPSHOT = 350_000;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "security_id", updatable = false)
    private Security security;

    @Column(updatable = false)
    private int version;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(updatable = false)
    private String snapshot;

    private Instant publishedAt;

    protected SecurityHistory() {
    }

    /**
     * Rejects a snapshot whose JSON takes more than 350 KB, which the
     * calculation service could not store.
     */
    public SecurityHistory(Security security, String snapshot) {
        if (snapshot.getBytes(StandardCharsets.UTF_8).length > MOST_BYTES_OF_A_SNAPSHOT) {
            throw new BrokenRuleException("snapshot-too-large",
                    "The security has too many events to be stored: its snapshot takes more than 350 KB."
                            + " Please register fewer events.",
                    Map.of());
        }

        this.security = security;
        this.version = security.getVersion();
        this.snapshot = snapshot;
    }

    @Override
    public void markPublished(Instant publishedAt) {
        this.publishedAt = publishedAt;
    }

    public Security getSecurity() {
        return security;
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
