package dev.liaskarllate.finmathly.registry.security;

import java.math.BigDecimal;
import java.time.LocalDate;

import dev.liaskarllate.finmathly.registry.audit.AuditedEntity;
import dev.liaskarllate.finmathly.registry.modality.EventType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * An event of the event schedule of a security. Maturity is never one: its
 * interest payment and its final amortization are implicit.
 */
@Entity
@Table(name = "event")
public class Event extends AuditedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "security_id", updatable = false)
    private Security security;

    @Column(updatable = false)
    private LocalDate eventDate;

    @Enumerated(EnumType.STRING)
    @Column(updatable = false)
    private EventType eventType;

    private BigDecimal amortizationFraction;

    protected Event() {
    }

    public Event(LocalDate eventDate, EventType eventType, BigDecimal amortizationFraction) {
        this.eventDate = eventDate;
        this.eventType = eventType;
        this.amortizationFraction = amortizationFraction;
    }

    void scheduleIn(Security security) {
        this.security = security;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public EventType getEventType() {
        return eventType;
    }

    public BigDecimal getAmortizationFraction() {
        return amortizationFraction;
    }
}
