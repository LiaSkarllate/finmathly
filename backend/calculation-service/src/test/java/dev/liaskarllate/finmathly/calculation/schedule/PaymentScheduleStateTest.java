package dev.liaskarllate.finmathly.calculation.schedule;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.calculation.cut.CutRule;
import dev.liaskarllate.finmathly.calculation.cut.IntermediateCut;
import dev.liaskarllate.finmathly.calculation.rejection.NotCalculableException;
import dev.liaskarllate.finmathly.calculation.security.Event;
import dev.liaskarllate.finmathly.calculation.security.EventType;

class PaymentScheduleStateTest {

    private static final LocalDate START = LocalDate.of(2026, 1, 1);
    private static final LocalDate APRIL = LocalDate.of(2026, 4, 1);
    private static final LocalDate JULY = LocalDate.of(2026, 7, 1);
    private static final IntermediateCut TRUNCATED_AT_14 = new IntermediateCut(CutRule.TRUNCATE, 14, "BOND");

    private final PaymentScheduleState atStart = PaymentScheduleState.atCompoundingStart(new BigDecimal("1000.00000000000000"), START);

    private static EventContext context(String compoundingFactor, String adjustmentFactor, String keptInterestGrowth) {
        return new EventContext(new BigDecimal(compoundingFactor), new BigDecimal(adjustmentFactor), new BigDecimal(keptInterestGrowth),
                new BigDecimal("1000.00"), TRUNCATED_AT_14);
    }

    private static Event interestPayment(LocalDate date) {
        return new Event(date, EventType.INTEREST_PAYMENT, null);
    }

    private static Event capitalization(LocalDate date) {
        return new Event(date, EventType.INTEREST_CAPITALIZATION, null);
    }

    private static Event amortization(LocalDate date, String fraction) {
        return new Event(date, EventType.AMORTIZATION, new BigDecimal(fraction));
    }

    @Test
    void anInterestPaymentPaysTheInterestOfTheAdjustedFaceValueAndStartsANewInterestPeriod() {
        PaymentScheduleState paid = atStart.apply(interestPayment(JULY), context("1.1", "1.02", "1"));

        assertThat(paid.payment().toPlainString()).isEqualTo("102.00000000000000");
        assertThat(paid.outstandingFaceValue()).isEqualTo(atStart.outstandingFaceValue());
        assertThat(paid.interestPeriodStart()).isEqualTo(JULY);
        assertThat(paid.keptInterestOnItsDate()).isEqualByComparingTo("0");
    }

    @Test
    void anInterestCapitalizationAddsTheInterestToTheOutstandingFaceValueWithoutItsMonetaryAdjustment() {
        PaymentScheduleState capitalized = atStart.apply(capitalization(JULY), context("1.1", "1.02", "1"));

        assertThat(capitalized.outstandingFaceValue().toPlainString()).isEqualTo("1100.00000000000000");
        assertThat(capitalized.payment()).isEqualByComparingTo("0");
        assertThat(capitalized.interestPeriodStart()).isEqualTo(JULY);
    }

    @Test
    void anAmortizationRepaysTheAdjustedAmortizedFaceValueAndKeepsItsInterest() {
        PaymentScheduleState amortized = atStart.apply(amortization(APRIL, "0.5"), context("1.1", "1.02", "1"));

        assertThat(amortized.payment().toPlainString()).isEqualTo("510.00000000000000");
        assertThat(amortized.outstandingFaceValue().toPlainString()).isEqualTo("500.00000000000000");
        assertThat(amortized.keptInterestOnItsDate().toPlainString()).isEqualTo("51.00000000000000");
        assertThat(amortized.keptInterestDate()).isEqualTo(APRIL);
        assertThat(amortized.interestPeriodStart()).isEqualTo(START);
    }

    @Test
    void anAmortizationAtTheStartOfAnInterestPeriodKeepsNoInterest() {
        PaymentScheduleState amortized = atStart.apply(amortization(START, "0.5"), context("1", "1.02", "1"));

        assertThat(amortized.keptInterestOnItsDate().toPlainString()).isEqualTo("0.00000000000000");
        assertThat(amortized.keptInterest(context("1.1", "1.02", "1")).toPlainString()).isEqualTo("0.00000000000000");
    }

    @Test
    void theKeptInterestGrowsUntilTheNextInterestEventWhichPaysIt() {
        PaymentScheduleState amortized = atStart.apply(amortization(APRIL, "0.5"), context("1.1", "1.02", "1"));
        EventContext onJuly = context("1.21", "1.02", "1.1");

        assertThat(amortized.keptInterest(onJuly).toPlainString()).isEqualTo("56.10000000000000");
        assertThat(amortized.adjustedFaceValue(onJuly).toPlainString()).isEqualTo("510.00000000000000");

        PaymentScheduleState paid = amortized.apply(interestPayment(JULY), onJuly);

        assertThat(paid.payment().toPlainString()).isEqualTo("163.20000000000000");
        assertThat(paid.keptInterestOnItsDate()).isEqualByComparingTo("0");
    }

    @Test
    void eachAmortizationOfAnInterestPeriodKeepsItsOwnInterest() {
        PaymentScheduleState first = atStart.apply(amortization(APRIL, "0.5"), context("1.1", "1", "1"));

        PaymentScheduleState second = first.apply(amortization(LocalDate.of(2026, 5, 1), "0.25"), context("1.21", "1", "1.1"));

        assertThat(second.outstandingFaceValue().toPlainString()).isEqualTo("250.00000000000000");
        assertThat(second.keptInterestOnItsDate().toPlainString()).isEqualTo("107.50000000000000");
        assertThat(second.keptInterestDate()).isEqualTo(LocalDate.of(2026, 5, 1));
        assertThat(second.payment().toPlainString()).isEqualTo("250.00000000000000");
    }

    @Test
    void aCapitalizationSettlesTheKeptInterestToo() {
        PaymentScheduleState amortized = atStart.apply(amortization(APRIL, "0.5"), context("1.1", "1", "1"));

        PaymentScheduleState capitalized = amortized.apply(capitalization(JULY), context("1.21", "1", "1.1"));

        assertThat(capitalized.outstandingFaceValue().toPlainString()).isEqualTo("660.00000000000000");
        assertThat(capitalized.keptInterestOnItsDate()).isEqualByComparingTo("0");
    }

    @Test
    void rejectsAnAmortizationThatLeavesNoOutstandingFaceValue() {
        PaymentScheduleState amortized = atStart.apply(amortization(APRIL, "0.6"), context("1", "1", "1"));

        assertThatThrownBy(() -> amortized.apply(amortization(JULY, "0.4"), context("1", "1", "1")))
                .isInstanceOfSatisfying(NotCalculableException.class, rejection -> {
                    assertThat(rejection.getType()).isEqualTo("outstanding-face-value-not-positive");
                    assertThat(rejection.getFields()).containsOnly(entry("eventDate", JULY));
                });
        assertThatThrownBy(() -> amortized.apply(amortization(JULY, "0.6"), context("1", "1", "1")))
                .isInstanceOf(NotCalculableException.class);
    }

    @Test
    void rejectsAnAmortizationThatLeavesANegativeDebt() {
        assertThatThrownBy(() -> atStart.apply(amortization(APRIL, "0.9"), context("0.05", "1", "1")))
                .isInstanceOfSatisfying(NotCalculableException.class, rejection -> {
                    assertThat(rejection.getType()).isEqualTo("debt-negative");
                    assertThat(rejection.getFields()).containsOnly(entry("eventDate", APRIL));
                });
    }

    @Test
    void rejectsACapitalizationThatWouldDivideByAnAdjustmentFactorCutToZero() {
        assertThatThrownBy(() -> atStart.apply(capitalization(JULY), context("1.1", "0.00000000000000", "1")))
                .isInstanceOfSatisfying(NotCalculableException.class,
                        rejection -> assertThat(rejection.getType()).isEqualTo("divisor-cut-to-zero"));
    }
}
