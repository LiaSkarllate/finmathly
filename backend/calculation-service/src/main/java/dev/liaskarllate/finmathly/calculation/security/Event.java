package dev.liaskarllate.finmathly.calculation.security;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

import org.springframework.lang.Nullable;

/** @param amortizationFraction present only in an amortization */
public record Event(LocalDate eventDate, EventType eventType, @Nullable BigDecimal amortizationFraction) {

    /** Rejects an event without its date or its type, with a NullPointerException that names the field. */
    public Event {
        Objects.requireNonNull(eventDate, "eventDate");
        Objects.requireNonNull(eventType, "eventType");
    }

    /**
     * Says whether the event settles the interest accrued, and so ends an
     * interest period: an interest payment and an interest capitalization
     * do, and an amortization does not.
     */
    public boolean endsAnInterestPeriod() {
        return switch (eventType) {
            case INTEREST_PAYMENT, INTEREST_CAPITALIZATION -> true;
            case AMORTIZATION -> false;
        };
    }

    /**
     * Tells whether the event pays the investor: an interest payment and an
     * amortization do, and an interest capitalization adds its interest to
     * the outstanding face value and pays nothing.
     */
    public boolean pays() {
        return switch (eventType) {
            case INTEREST_PAYMENT, AMORTIZATION -> true;
            case INTEREST_CAPITALIZATION -> false;
        };
    }
}
