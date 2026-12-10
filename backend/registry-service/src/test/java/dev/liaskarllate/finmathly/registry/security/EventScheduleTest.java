package dev.liaskarllate.finmathly.registry.security;

import static dev.liaskarllate.finmathly.registry.modality.EventType.AMORTIZATION;
import static dev.liaskarllate.finmathly.registry.modality.EventType.INTEREST_CAPITALIZATION;
import static dev.liaskarllate.finmathly.registry.modality.EventType.INTEREST_PAYMENT;
import static dev.liaskarllate.finmathly.registry.rule.BrokenRules.assertBroken;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class EventScheduleTest {

    private static final LocalDate JANUARY_15 = LocalDate.of(2027, 1, 15);
    private static final LocalDate JULY_15 = LocalDate.of(2027, 7, 15);

    private static Event amortization(LocalDate date, String fraction) {
        return new Event(date, AMORTIZATION, new BigDecimal(fraction));
    }

    @Test
    void anAmortizationHasAnAmortizationFraction() {
        assertBroken("amortization-fraction-required", Map.of("eventDate", JANUARY_15),
                () -> new Event(JANUARY_15, AMORTIZATION, null));
    }

    @Test
    void onlyAnAmortizationHasAnAmortizationFraction() {
        assertBroken("amortization-fraction-not-allowed", Map.of("eventDate", JANUARY_15),
                () -> new Event(JANUARY_15, INTEREST_PAYMENT, new BigDecimal("0.5")));
    }

    @Test
    void anAmortizationFractionIsGreaterThanZeroAndLessThanOne() {
        assertThatCode(() -> amortization(JANUARY_15, "0.999")).doesNotThrowAnyException();
        assertBroken("amortization-fraction-out-of-range", Map.of("eventDate", JANUARY_15),
                () -> amortization(JANUARY_15, "0"));
        assertBroken("amortization-fraction-out-of-range", Map.of("eventDate", JANUARY_15),
                () -> amortization(JANUARY_15, "1"));
    }

    @Test
    void aDateHasOneEventOfEachTypeAtMost() {
        assertBroken("event-repeated", Map.of("eventDate", JANUARY_15, "eventType", AMORTIZATION),
                () -> new EventSchedule(List.of(amortization(JANUARY_15, "0.2"), amortization(JANUARY_15, "0.3"))));
    }

    @Test
    void anInterestPaymentAndAnInterestCapitalizationNeverFallOnTheSameDate() {
        assertBroken("payment-and-capitalization-on-same-date", Map.of("eventDate", JANUARY_15),
                () -> new EventSchedule(List.of(new Event(JANUARY_15, INTEREST_PAYMENT, null),
                        new Event(JANUARY_15, INTEREST_CAPITALIZATION, null))));
    }

    @Test
    void anAmortizationMayFallOnTheDateOfAnInterestEvent() {
        assertThatCode(() -> new EventSchedule(List.of(new Event(JANUARY_15, INTEREST_PAYMENT, null),
                amortization(JANUARY_15, "0.5")))).doesNotThrowAnyException();
    }

    @Test
    void keepsItsEventsInDateOrder() {
        EventSchedule schedule = new EventSchedule(List.of(new Event(JULY_15, INTEREST_PAYMENT, null),
                new Event(JANUARY_15, INTEREST_CAPITALIZATION, null)));

        assertThat(schedule.events()).extracting(Event::getEventDate).containsExactly(JANUARY_15, JULY_15);
    }

    @Test
    void anInterestPeriodEndsOnEachInterestPaymentOrCapitalizationAndOnTheMaturityDate() {
        LocalDate compoundingStartDate = LocalDate.of(2026, 7, 15);
        LocalDate maturityDate = LocalDate.of(2028, 1, 15);
        EventSchedule schedule = new EventSchedule(List.of(new Event(JANUARY_15, INTEREST_CAPITALIZATION, null),
                amortization(LocalDate.of(2027, 4, 15), "0.5"), new Event(JULY_15, INTEREST_PAYMENT, null)));

        assertThat(schedule.interestPeriods(compoundingStartDate, maturityDate)).containsExactly(
                new InterestPeriod(compoundingStartDate, JANUARY_15),
                new InterestPeriod(JANUARY_15, JULY_15),
                new InterestPeriod(JULY_15, maturityDate));
    }

    @Test
    void aScheduleWithoutInterestEventsHasOneInterestPeriodFromTheCompoundingStartDateToTheMaturityDate() {
        assertThat(new EventSchedule(List.of()).interestPeriods(JANUARY_15, JULY_15))
                .containsExactly(new InterestPeriod(JANUARY_15, JULY_15));
    }
}
