package dev.liaskarllate.finmathly.registry.security;

import java.time.Instant;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import dev.liaskarllate.finmathly.registry.audit.AuditedEntity;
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
public class SecurityHistory extends AuditedEntity {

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

    public SecurityHistory(Security security, String snapshot) {
        this.security = security;
        this.version = security.getVersion();
        this.snapshot = snapshot;
    }

    public void markPublished(Instant publishedAt) {
        this.publishedAt = publishedAt;
    }

    public Security getSecurity() {
        return security;
    }

    public int getVersion() {
        return version;
    }

    public String getSnapshot() {
        return snapshot;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }
}
