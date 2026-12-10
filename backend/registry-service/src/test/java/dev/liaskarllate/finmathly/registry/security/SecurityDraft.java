package dev.liaskarllate.finmathly.registry.security;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import dev.liaskarllate.finmathly.registry.index.Index;
import dev.liaskarllate.finmathly.registry.modality.EventType;
import dev.liaskarllate.finmathly.registry.modality.Modality;

/** The attributes of a security before its rules are checked, so that a test can break one at a time. */
public final class SecurityDraft {

    String code;
    String name;
    Modality modality;
    BigDecimal faceValueAtIssue;
    LocalDate issueDate;
    LocalDate compoundingStartDate;
    LocalDate adjustmentStartDate;
    LocalDate maturityDate;
    BigDecimal contractualRate;
    Index index;
    BigDecimal indexPercentage;
    AmortizationBase amortizationBase;
    List<Event> events = new ArrayList<>();

    SecurityDraft with(Consumer<SecurityDraft> change) {
        change.accept(this);
        return this;
    }

    SecurityDraft withEvent(String eventDate, EventType eventType, String amortizationFraction) {
        events.add(new Event(LocalDate.parse(eventDate), eventType,
                amortizationFraction == null ? null : new BigDecimal(amortizationFraction)));
        return this;
    }

    SecurityDraft withoutEventOn(String eventDate) {
        events.removeIf(event -> event.getEventDate().equals(LocalDate.parse(eventDate)));
        return this;
    }

    public SecurityAttributes build() {
        return new SecurityAttributes(code, name, modality, faceValueAtIssue, issueDate, compoundingStartDate,
                adjustmentStartDate, maturityDate, contractualRate, index, indexPercentage, amortizationBase,
                new EventSchedule(events));
    }
}
