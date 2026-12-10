package dev.liaskarllate.finmathly.registry.security;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dev.liaskarllate.finmathly.registry.modality.EventType;
import dev.liaskarllate.finmathly.registry.rule.BrokenRuleException;

public final class EventSchedule {

    private final List<Event> events;

    /**
     * Puts the events in date order. Rejects two events of the same type on
     * the same date, and an interest payment and an interest capitalization on
     * the same date.
     */
    public EventSchedule(List<Event> events) {
        this.events = events.stream()
                .sorted(Comparator.comparing(Event::getEventDate).thenComparing(Event::getEventType))
                .toList();
        requireNoRepeatedEvent();
        requireOneInterestEventPerDate();
    }

    private void requireNoRepeatedEvent() {
        Set<Map.Entry<LocalDate, EventType>> seen = new HashSet<>();

        for (Event event : events) {
            if (!seen.add(Map.entry(event.getEventDate(), event.getEventType()))) {
                throw new BrokenRuleException("event-repeated",
                        "The event schedule has two " + event.getEventType() + " events on " + event.getEventDate()
                                + ", and a date has one event of each type at most. Please remove one of them.",
                        Map.of("eventDate", event.getEventDate(), "eventType", event.getEventType()));
            }
        }
    }

    private void requireOneInterestEventPerDate() {
        Set<LocalDate> interestDates = new HashSet<>();

        for (Event event : events) {
            if (event.settlesTheAccruedInterest() && !interestDates.add(event.getEventDate())) {
                throw new BrokenRuleException("payment-and-capitalization-on-same-date",
                        "An interest payment and an interest capitalization fall on " + event.getEventDate()
                                + ", and each of them settles all the accrued interest. Please keep one of them.",
                        Map.of("eventDate", event.getEventDate()));
            }
        }
    }

    public List<Event> events() {
        return events;
    }

    public boolean hasAmortization() {
        return events.stream().anyMatch(event -> event.getEventType() == EventType.AMORTIZATION);
    }

    public boolean hasInterestCapitalization() {
        return events.stream().anyMatch(event -> event.getEventType() == EventType.INTEREST_CAPITALIZATION);
    }

    public BigDecimal sumOfAmortizationFractions() {
        return events.stream()
                .filter(event -> event.getEventType() == EventType.AMORTIZATION)
                .map(Event::getAmortizationFraction)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Returns the interest periods of a security in date order. The first
     * starts on the compounding start date, each interest payment or interest
     * capitalization ends one and starts the next, and the last ends on the
     * maturity date.
     */
    public List<InterestPeriod> interestPeriods(LocalDate compoundingStartDate, LocalDate maturityDate) {
        List<InterestPeriod> periods = new ArrayList<>();
        LocalDate periodStartDate = compoundingStartDate;

        for (Event event : events) {
            if (event.settlesTheAccruedInterest()) {
                periods.add(new InterestPeriod(periodStartDate, event.getEventDate()));
                periodStartDate = event.getEventDate();
            }
        }

        periods.add(new InterestPeriod(periodStartDate, maturityDate));
        return periods;
    }
}
