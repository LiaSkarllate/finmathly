package dev.liaskarllate.finmathly.calculation.price;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.calculation.cut.CutRule;
import dev.liaskarllate.finmathly.calculation.index.InMemoryIndexValueReader;
import dev.liaskarllate.finmathly.calculation.index.IndexFactorCalculators;
import dev.liaskarllate.finmathly.calculation.index.IndexValueType;
import dev.liaskarllate.finmathly.calculation.rejection.NotCalculableException;
import dev.liaskarllate.finmathly.calculation.schedule.PaymentSchedule;
import dev.liaskarllate.finmathly.calculation.schedule.SecurityFactors;
import dev.liaskarllate.finmathly.calculation.security.AmortizationBase;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshot;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshots;

class ParUnitPriceComponentsTest {

    private static final LocalDate MARCH = LocalDate.of(2026, 3, 15);
    private static final LocalDate APRIL = LocalDate.of(2026, 4, 15);
    private static final LocalDate MAY = LocalDate.of(2026, 5, 15);
    private static final LocalDate THIRD_BUSINESS_DAY = LocalDate.of(2026, 4, 20);

    private final InMemoryIndexValueReader ipca = new InMemoryIndexValueReader(SecuritySnapshots.IPCA, IndexValueType.MONTHLY_INDEX_NUMBER)
            .with("2025-12-01", "1000")
            .with("2026-01-01", "1010")
            .with("2026-02-01", "1020.1")
            .with("2026-03-01", "1030.301")
            .with("2026-04-01", "1040.60401");
    private final InMemoryIndexValueReader di = new InMemoryIndexValueReader(SecuritySnapshots.DI, IndexValueType.DAILY_RATE)
            .with("2026-04-16", "0.10")
            .with("2026-04-17", "0.12");

    private static ParUnitPriceComponents componentsOf(SecuritySnapshot snapshot, InMemoryIndexValueReader values, LocalDate date) {
        SecurityFactors factors = new SecurityFactors(snapshot, IndexFactorCalculators.readingFrom(values));
        return ParUnitPriceComponents.on(date, snapshot, factors, new PaymentSchedule(snapshot, factors));
    }

    private static String parUnitPriceOf(SecuritySnapshots security, InMemoryIndexValueReader values, LocalDate date) {
        SecuritySnapshot snapshot = security.build();
        return componentsOf(snapshot, values, date).parUnitPrice(snapshot).toPlainString();
    }

    private static BigDecimal decimal(String value) {
        return new BigDecimal(value);
    }

    @Test
    void theSamplePriceOfTheFrontendHasAParUnitPriceOf1039Point796104() {
        SecuritySnapshot ntnF = SecuritySnapshots.ntnF2035().build();

        ParUnitPriceComponents components = componentsOf(ntnF, ipca, LocalDate.of(2026, 11, 30));

        assertThat(components).isEqualTo(new ParUnitPriceComponents(decimal("1000.00000000000000"), null, null, null,
                decimal("1000.00000000000000"), LocalDate.of(2026, 7, 1), 104L, null, 127L, decimal("0.40944881889763"), decimal("0.10"),
                decimal("1.03979610448219"), null, decimal("1.03979610448219"), decimal("0.00000000000000")));
        assertThat(components.parUnitPrice(ntnF).toPlainString()).isEqualTo("1039.796104");
    }

    @Test
    void onAnInterestPaymentDateTheParUnitPriceIsTheValueAfterThePayment() {
        SecuritySnapshot ntnF = SecuritySnapshots.ntnF2035().build();

        ParUnitPriceComponents dayBefore = componentsOf(ntnF, ipca, LocalDate.of(2026, 6, 30));
        ParUnitPriceComponents couponDate = componentsOf(ntnF, ipca, LocalDate.of(2026, 7, 1));

        assertThat(dayBefore.interestPeriodStartDate()).isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(dayBefore.businessDaysSincePeriodStart()).isEqualTo(121);
        assertThat(dayBefore.businessDaysInPeriod()).isEqualTo(122);
        assertThat(dayBefore.termInYears().toPlainString()).isEqualTo("0.49590163934426");
        assertThat(dayBefore.rateFactor().toPlainString()).isEqualTo("1.04839924719040");
        assertThat(dayBefore.parUnitPrice(ntnF).toPlainString()).isEqualTo("1048.399247");

        assertThat(couponDate.interestPeriodStartDate()).isEqualTo(LocalDate.of(2026, 7, 1));
        assertThat(couponDate.businessDaysSincePeriodStart()).isZero();
        assertThat(couponDate.businessDaysInPeriod()).isEqualTo(127);
        assertThat(couponDate.termInYears().toPlainString()).isEqualTo("0.00000000000000");
        assertThat(couponDate.rateFactor().toPlainString()).isEqualTo("1.00000000000000");
        assertThat(couponDate.parUnitPrice(ntnF).toPlainString()).isEqualTo("1000.000000");
    }

    @Test
    void theMonetaryAdjustmentEntersTheAdjustedFaceValue() {
        SecuritySnapshot bond = SecuritySnapshots.inflationBond().build();

        ParUnitPriceComponents components = componentsOf(bond, ipca, MARCH);

        assertThat(components).isEqualTo(new ParUnitPriceComponents(decimal("1000.00000000000000"), decimal("1.00"), LocalDate.of(2026, 1, 15),
                decimal("1.02010000000000"), decimal("1020.10000000000000"), LocalDate.of(2026, 1, 15), null, 59L, null,
                decimal("0.16388888888888"), decimal("0.21"), decimal("1.03173366678939"), null, decimal("1.03173366678939"),
                decimal("0.00000000000000")));
        assertThat(components.parUnitPrice(bond).toPlainString()).isEqualTo("1052.471513");
    }

    @Test
    void theKeptInterestOfAnAmortizationEntersTheParUnitPriceAndGrowsWithTheDebt() {
        SecuritySnapshot bond = SecuritySnapshots.inflationBond().withAmortization(APRIL, "0.5", AmortizationBase.FACE_VALUE_AT_ISSUE).build();

        ParUnitPriceComponents onTheAmortizationDate = componentsOf(bond, ipca, APRIL);
        ParUnitPriceComponents aMonthLater = componentsOf(bond, ipca, MAY);

        assertThat(onTheAmortizationDate.outstandingFaceValue().toPlainString()).isEqualTo("500.00000000000000");
        assertThat(onTheAmortizationDate.adjustedFaceValue().toPlainString()).isEqualTo("515.15050000000000");
        assertThat(onTheAmortizationDate.keptInterest().toPlainString()).isEqualTo("25.14390253927685");
        assertThat(onTheAmortizationDate.parUnitPrice(bond).toPlainString()).isEqualTo("565.438305");

        assertThat(aMonthLater.adjustmentFactor().toPlainString()).isEqualTo("1.04060401000000");
        assertThat(aMonthLater.adjustedFaceValue().toPlainString()).isEqualTo("520.30200500000000");
        assertThat(aMonthLater.calendarDaysSincePeriodStart()).isEqualTo(120);
        assertThat(aMonthLater.termInYears().toPlainString()).isEqualTo("0.33333333333333");
        assertThat(aMonthLater.compoundingFactor().toPlainString()).isEqualTo("1.06560223676661");
        assertThat(aMonthLater.keptInterest().toPlainString()).isEqualTo("25.80196841586283");
        assertThat(aMonthLater.parUnitPrice(bond).toPlainString()).isEqualTo("580.236948");
    }

    @Test
    void anIndexFactorOnTheRateFactorEntersTheCompoundingFactor() {
        SecuritySnapshot debenture = SecuritySnapshots.diDebenture().build();

        ParUnitPriceComponents components = componentsOf(debenture, di, THIRD_BUSINESS_DAY);

        assertThat(components).isEqualTo(new ParUnitPriceComponents(decimal("1000.00000000000000"), decimal("1.00"), null, null,
                decimal("1000.00000000000000"), LocalDate.of(2026, 4, 16), 2L, null, null, decimal("0.00793650793650"), decimal("0.02"),
                decimal("1.00015717605956"), decimal("1.00082827483470"), decimal("1.00098558107923"), decimal("0.00000000000000")));
        assertThat(components.parUnitPrice(debenture).toPlainString()).isEqualTo("1000.985581");
    }

    @Test
    void aSecurityWithoutAContractualRateHasNoRateFactorAmongItsComponents() {
        SecuritySnapshot bill = SecuritySnapshots.diBill().build();

        ParUnitPriceComponents components = componentsOf(bill, di, THIRD_BUSINESS_DAY);

        assertThat(components).isEqualTo(new ParUnitPriceComponents(decimal("1000.00000000000000"), decimal("1.00"), null, null,
                decimal("1000.00000000000000"), LocalDate.of(2026, 4, 16), null, null, null, null, null, null, decimal("1.00082827483470"),
                decimal("1.00082827483470"), decimal("0.00000000000000")));
        assertThat(components.parUnitPrice(bill).toPlainString()).isEqualTo("1000.828274");
    }

    @Test
    void aSecurityWithoutASourceOfInterestHasNoInterestPeriodAmongItsComponents() {
        SecuritySnapshot note = SecuritySnapshots.inflationNote().build();

        ParUnitPriceComponents components = componentsOf(note, ipca, MARCH);

        assertThat(components).isEqualTo(new ParUnitPriceComponents(decimal("1000.00000000000000"), decimal("1.00"), LocalDate.of(2026, 1, 15),
                decimal("1.02010000000000"), decimal("1020.10000000000000"), null, null, null, null, null, null, null, null,
                decimal("1.00000000000000"), decimal("0.00000000000000")));
        assertThat(components.parUnitPrice(note).toPlainString()).isEqualTo("1020.100000");
    }

    @Test
    void theOutputCutRuleCutsTheParUnitPrice() {
        LocalDate date = LocalDate.of(2026, 11, 30);

        assertThat(parUnitPriceOf(SecuritySnapshots.ntnF2035().cutBy(CutRule.TRUNCATE, 14, CutRule.ROUND, 2), ipca, date)).isEqualTo("1039.80");
        assertThat(parUnitPriceOf(SecuritySnapshots.ntnF2035().cutBy(CutRule.TRUNCATE, 14, CutRule.NONE, null), ipca, date))
                .isEqualTo("1039.79610448219000");
    }

    @Test
    void rejectsADateThatNeedsAnIndexValueNotHeld() {
        SecuritySnapshot bond = SecuritySnapshots.inflationBond().build();
        InMemoryIndexValueReader untilJanuary = new InMemoryIndexValueReader(SecuritySnapshots.IPCA, IndexValueType.MONTHLY_INDEX_NUMBER)
                .with("2025-12-01", "1000")
                .with("2026-01-01", "1010");

        assertThatThrownBy(() -> componentsOf(bond, untilJanuary, MARCH))
                .isInstanceOfSatisfying(NotCalculableException.class, rejection -> {
                    assertThat(rejection.getType()).isEqualTo("index-value-missing");
                    assertThat(rejection.getFields()).containsEntry("missingReferenceDate", LocalDate.of(2026, 2, 1))
                            .containsEntry("date", MARCH)
                            .containsEntry("latestUsableDate", LocalDate.of(2026, 2, 15));
                });
    }
}
