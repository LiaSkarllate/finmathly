package dev.liaskarllate.finmathly.calculation.schedule;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.SortedMap;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.calculation.index.InMemoryIndexValueReader;
import dev.liaskarllate.finmathly.calculation.index.IndexFactorCalculators;
import dev.liaskarllate.finmathly.calculation.index.IndexValueType;
import dev.liaskarllate.finmathly.calculation.security.AmortizationBase;
import dev.liaskarllate.finmathly.calculation.security.EventType;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshot;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshots;

class PaymentScheduleTest {

    private static final LocalDate START = LocalDate.of(2026, 1, 1);
    private static final LocalDate AFTER_180_DAYS = LocalDate.of(2026, 6, 30);
    private static final LocalDate MATURITY = LocalDate.of(2026, 12, 27);

    private final InMemoryIndexValueReader ipca = new InMemoryIndexValueReader(SecuritySnapshots.IPCA, IndexValueType.MONTHLY_INDEX_NUMBER)
            .with("2025-12-01", "1000")
            .with("2026-01-01", "1010")
            .with("2026-02-01", "1020.1")
            .with("2026-03-01", "1030.301")
            .with("2026-04-01", "1040.60401")
            .with("2026-05-01", "1051.0100501")
            .with("2026-06-01", "1061.520150601");

    private PaymentSchedule scheduleOf(SecuritySnapshots security) {
        SecuritySnapshot snapshot = security.build();
        return new PaymentSchedule(snapshot, new SecurityFactors(snapshot, IndexFactorCalculators.readingFrom(ipca)));
    }

    private static List<String> plain(SortedMap<LocalDate, BigDecimal> payments) {
        return payments.values().stream().map(BigDecimal::toPlainString).toList();
    }

    @Test
    void aSemiannualCouponOfTenPerCentPays48Point80884817015000Per1000OfFaceValue() {
        SortedMap<LocalDate, BigDecimal> payments = scheduleOf(SecuritySnapshots.ntnF2029()).paymentsAfter(LocalDate.of(2026, 1, 2));

        assertThat(payments.keySet()).containsExactly(LocalDate.of(2026, 7, 1), LocalDate.of(2027, 1, 1), LocalDate.of(2027, 7, 1),
                LocalDate.of(2028, 1, 1), LocalDate.of(2028, 7, 1), LocalDate.of(2029, 1, 1));
        assertThat(plain(payments)).containsExactly("48.80884817015000", "48.80884817015000", "48.80884817015000", "48.80884817015000",
                "48.80884817015000", "1048.80884817015000");
    }

    @Test
    void thePaymentsAreThoseAfterTheDate() {
        PaymentSchedule ntnF = scheduleOf(SecuritySnapshots.ntnF2029());

        assertThat(ntnF.paymentsAfter(LocalDate.of(2028, 6, 30)).keySet()).containsExactly(LocalDate.of(2028, 7, 1), LocalDate.of(2029, 1, 1));
        assertThat(ntnF.paymentsAfter(LocalDate.of(2028, 7, 1)).keySet()).containsExactly(LocalDate.of(2029, 1, 1));
    }

    @Test
    void aSecurityWithoutASourceOfInterestRepaysItsFaceValueAtMaturity() {
        SortedMap<LocalDate, BigDecimal> payments = scheduleOf(SecuritySnapshots.ltn2029()).paymentsAfter(LocalDate.of(2026, 1, 2));

        assertThat(payments.keySet()).containsExactly(LocalDate.of(2029, 1, 1));
        assertThat(plain(payments)).containsExactly("1000.00000000000000");
    }

    @Test
    void theMaturityPaysTheInterestOfTheLastPeriodAndTheFaceValue() {
        assertThat(plain(scheduleOf(SecuritySnapshots.fixedRateBond()).paymentsAfter(START))).containsExactly("1210.00000000000000");
    }

    @Test
    void anAmortizationBetweenInterestEventsKeepsItsInterestUntilTheMaturity() {
        SecuritySnapshots bond = SecuritySnapshots.fixedRateBond().withAmortization(AFTER_180_DAYS, "0.5", AmortizationBase.FACE_VALUE_AT_ISSUE);

        SortedMap<LocalDate, BigDecimal> payments = scheduleOf(bond).paymentsAfter(START);

        assertThat(payments.keySet()).containsExactly(AFTER_180_DAYS, MATURITY);
        assertThat(plain(payments)).containsExactly("500.00000000000000", "660.00000000000000");
    }

    @Test
    void anInterestPaymentAndAnAmortizationOfOneDateFormASinglePaymentAndKeepNoInterest() {
        SecuritySnapshots bond = SecuritySnapshots.fixedRateBond()
                .withAmortization(AFTER_180_DAYS, "0.5", AmortizationBase.OUTSTANDING_FACE_VALUE)
                .withEvent(AFTER_180_DAYS, EventType.INTEREST_PAYMENT);
        PaymentSchedule schedule = scheduleOf(bond);

        assertThat(plain(schedule.paymentsAfter(START))).containsExactly("600.00000000000000", "550.00000000000000");
        assertThat(schedule.stateOn(AFTER_180_DAYS).keptInterestOnItsDate()).isEqualByComparingTo("0");
    }

    @Test
    void anInterestCapitalizationPaysNothingAndRaisesTheFaceValueThatTheMaturityRepays() {
        SecuritySnapshots bond = SecuritySnapshots.fixedRateBond().withEvent(AFTER_180_DAYS, EventType.INTEREST_CAPITALIZATION);
        PaymentSchedule schedule = scheduleOf(bond);

        assertThat(plain(schedule.paymentsAfter(START))).containsExactly("1210.00000000000000");
        assertThat(schedule.stateOn(AFTER_180_DAYS).outstandingFaceValue().toPlainString()).isEqualTo("1100.00000000000000");
    }

    @Test
    void aDateWithOnlyAnInterestCapitalizationIsNotAmongThePayments() {
        SecuritySnapshots bond = SecuritySnapshots.fixedRateBond().withEvent(AFTER_180_DAYS, EventType.INTEREST_CAPITALIZATION);

        assertThat(scheduleOf(bond).paymentsAfter(START).keySet()).doesNotContain(AFTER_180_DAYS);
    }

    @Test
    void aDateWithAnInterestCapitalizationAndAnAmortizationIsAmongThePayments() {
        SecuritySnapshots bond = SecuritySnapshots.fixedRateBond()
                .withEvent(AFTER_180_DAYS, EventType.INTEREST_CAPITALIZATION)
                .withAmortization(AFTER_180_DAYS, "0.5", AmortizationBase.FACE_VALUE_AT_ISSUE);

        assertThat(scheduleOf(bond).paymentsAfter(START).keySet()).contains(AFTER_180_DAYS);
    }

    @Test
    void theStateOnADateComesAfterTheEventsOfThatDate() {
        PaymentSchedule ntnF = scheduleOf(SecuritySnapshots.ntnF2029());

        assertThat(ntnF.stateOn(LocalDate.of(2026, 6, 30)).interestPeriodStart()).isEqualTo(START);
        assertThat(ntnF.stateOn(LocalDate.of(2026, 7, 1)).interestPeriodStart()).isEqualTo(LocalDate.of(2026, 7, 1));
        assertThat(ntnF.interestPeriodEnd(LocalDate.of(2026, 7, 1))).isEqualTo(LocalDate.of(2027, 1, 1));
        assertThat(ntnF.interestPeriodEnd(LocalDate.of(2028, 7, 1))).isEqualTo(LocalDate.of(2029, 1, 1));
    }

    @Test
    void theMonetaryAdjustmentEntersTheAmortizationTheKeptInterestAndTheMaturity() {
        SecuritySnapshots bond = SecuritySnapshots.inflationBond()
                .withAmortization(LocalDate.of(2026, 4, 15), "0.5", AmortizationBase.FACE_VALUE_AT_ISSUE);
        PaymentSchedule schedule = scheduleOf(bond);

        SortedMap<LocalDate, BigDecimal> payments = schedule.paymentsAfter(LocalDate.of(2026, 1, 15));
        PaymentScheduleState afterTheAmortization = schedule.stateOn(LocalDate.of(2026, 4, 15));

        assertThat(payments.keySet()).containsExactly(LocalDate.of(2026, 4, 15), LocalDate.of(2026, 7, 15));
        assertThat(plain(payments)).containsExactly("515.15050000000000", "611.32991654739349");
        assertThat(afterTheAmortization.keptInterestOnItsDate().toPlainString()).isEqualTo("25.14390253927685");
        assertThat(schedule.contextOn(LocalDate.of(2026, 7, 15), afterTheAmortization).keptInterestGrowth().toPlainString())
                .isEqualTo("1.08116112944004");
    }
}
