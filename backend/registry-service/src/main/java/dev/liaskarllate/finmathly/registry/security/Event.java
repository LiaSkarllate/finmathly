package dev.liaskarllate.finmathly.registry.security;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;

import dev.liaskarllate.finmathly.registry.audit.AuditedEntity;
import dev.liaskarllate.finmathly.registry.modality.EventType;
import dev.liaskarllate.finmathly.registry.rule.BrokenRuleException;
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

    /**
     * Rejects an amortization without an amortization fraction, another event
     * with one, and a fraction that is not greater than 0 and less than 1.
     */
    public Event(LocalDate eventDate, EventType eventType, BigDecimal amortizationFraction) {
        this.eventDate = eventDate;
        this.eventType = eventType;
        this.amortizationFraction = amortizationFraction;
        requireAmortizationFractionOnlyInAnAmortization();
        requireAmortizationFractionThatRepaysPartOfTheFaceValue();
    }

    private void requireAmortizationFractionOnlyInAnAmortization() {
        boolean amortization = eventType == EventType.AMORTIZATION;

        if (amortization && amortizationFraction == null) {
            throw new BrokenRuleException("amortization-fraction-required",
                    "The amortization on " + eventDate + " has no amortization fraction, so it does not say how much"
                            + " of the face value it repays. Please type its amortization fraction.",
                    Map.of("eventDate", eventDate));
        }

        if (!amortization && amortizationFraction != null) {
            throw new BrokenRuleException("amortization-fraction-not-allowed",
                    "The event on " + eventDate + " is not an amortization and has an amortization fraction, which"
                            + " only an amortization has. Please clear its amortization fraction.",
                    Map.of("eventDate", eventDate));
        }
    }

    private void requireAmortizationFractionThatRepaysPartOfTheFaceValue() {
        if (amortizationFraction != null
                && (amortizationFraction.signum() <= 0 || amortizationFraction.compareTo(BigDecimal.ONE) >= 0)) {
            throw new BrokenRuleException("amortization-fraction-out-of-range",
                    "The amortization fraction on " + eventDate + " is " + amortizationFraction.toPlainString()
                            + ", and an intermediate amortization repays only part of the face value."
                            + " Please type a fraction greater than 0 and less than 1.",
                    Map.of("eventDate", eventDate));
        }
    }

    void scheduleIn(Security security) {
        this.security = security;
    }

    Map.Entry<LocalDate, EventType> dateAndType() {
        return Map.entry(eventDate, eventType);
    }

    /**
     * Takes the amortization fraction of the event that a new event schedule
     * has on the same date and of the same type, with the decimal places
     * that the user typed.
     *
     * @return whether the fraction changed, in its number or in its places
     */
    boolean takeTheAmortizationFractionOf(Event replacement) {
        if (Objects.equals(amortizationFraction, replacement.amortizationFraction)) {
            return false;
        }
        amortizationFraction = replacement.amortizationFraction;
        return true;
    }

    boolean settlesTheAccruedInterest() {
        return switch (eventType) {
            case INTEREST_PAYMENT, INTEREST_CAPITALIZATION -> true;
            case AMORTIZATION -> false;
        };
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
