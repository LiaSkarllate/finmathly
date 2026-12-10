package dev.liaskarllate.finmathly.calculation.price;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.calculation.cut.CutRule;
import dev.liaskarllate.finmathly.calculation.index.InMemoryIndexValueReader;
import dev.liaskarllate.finmathly.calculation.index.IndexFactorCalculators;
import dev.liaskarllate.finmathly.calculation.index.IndexValueType;
import dev.liaskarllate.finmathly.calculation.security.AmortizationBase;
import dev.liaskarllate.finmathly.calculation.security.EventType;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshots;

class PriceCalculatorTest {

    private static final LocalDate BOND_START = LocalDate.of(2026, 1, 1);
    private static final LocalDate BOND_AFTER_180_DAYS = LocalDate.of(2026, 6, 30);

    private final InMemoryIndexValueReader ipca = new InMemoryIndexValueReader(SecuritySnapshots.IPCA, IndexValueType.MONTHLY_INDEX_NUMBER)
            .with("2025-12-01", "1000")
            .with("2026-01-01", "1010")
            .with("2026-02-01", "1020.1");
    private final PriceCalculator calculator = new PriceCalculator(IndexFactorCalculators.readingFrom(ipca));

    private Price priceOf(SecuritySnapshots security, LocalDate calculationDate, String marketRate) {
        return calculator.calculate(security.build(), calculationDate, marketRate == null ? null : new BigDecimal(marketRate));
    }

    @Test
    void theSamplePriceOfTheFrontendIs851Point505947AtADiscountToItsParUnitPrice() {
        Price price = priceOf(SecuritySnapshots.ntnF2035(), LocalDate.of(2026, 11, 30), "0.1425");

        assertThat(price.unitPrice().toPlainString()).isEqualTo("851.505947");
        assertThat(price.parUnitPrice().toPlainString()).isEqualTo("1039.796104");
        assertThat(price.reading()).isEqualTo(PriceReading.DISCOUNT);
        assertThat(price.parUnitPriceComponents().rateFactor().toPlainString()).isEqualTo("1.03979610448219");
        assertThat(price.paymentSchedule()).extracting(Payment::days).containsExactly(23L, 146L, 274L, 398L, 522L, 646L, 771L, 894L, 1023L,
                1145L, 1275L, 1399L, 1527L, 1651L, 1778L, 1902L, 2026L);
        assertThat(price.paymentSchedule().get(1)).isEqualTo(new Payment(LocalDate.of(2027, 7, 1), 146, new BigDecimal("48.80884817015000"),
                new BigDecimal("45.18337752744138")));
        assertThat(price.paymentSchedule().getLast()).isEqualTo(new Payment(LocalDate.of(2035, 1, 1), 2026,
                new BigDecimal("1048.80884817015000"), new BigDecimal("359.37742398820031")));
    }

    @Test
    void theOutputCutRuleCutsTheSumOfThePresentValues() {
        Price rounded = priceOf(SecuritySnapshots.ntnF2035().cutBy(CutRule.TRUNCATE, 14, CutRule.ROUND, 2), LocalDate.of(2026, 11, 30), "0.1425");
        Price uncut = priceOf(SecuritySnapshots.ntnF2035().cutBy(CutRule.TRUNCATE, 14, CutRule.NONE, null), LocalDate.of(2026, 11, 30), "0.1425");

        assertThat(rounded.unitPrice().toPlainString()).isEqualTo("851.51");
        assertThat(uncut.unitPrice().toPlainString()).isEqualTo("851.50594728676987");
    }

    @Test
    void withoutAMarketRateThePriceIsTheParUnitPriceAlone() {
        Price price = priceOf(SecuritySnapshots.ntnF2035(), LocalDate.of(2026, 11, 30), null);

        assertThat(price.parUnitPrice().toPlainString()).isEqualTo("1039.796104");
        assertThat(price.parUnitPriceComponents()).isNotNull();
        assertThat(price.unitPrice()).isNull();
        assertThat(price.reading()).isNull();
        assertThat(price.paymentSchedule()).isEmpty();
    }

    @Test
    void aSecurityWithoutAContractualRateIsReadAgainstItsFaceValueAtIssue() {
        Price price = priceOf(SecuritySnapshots.ltn2029(), LocalDate.of(2026, 1, 2), "0.1325");

        assertThat(price.unitPrice().toPlainString()).isEqualTo("691.195443");
        assertThat(price.reading()).isEqualTo(PriceReading.DISCOUNT);
        assertThat(price.parUnitPrice()).isNull();
        assertThat(price.parUnitPriceComponents()).isNull();
        assertThat(price.paymentSchedule()).containsExactly(new Payment(LocalDate.of(2029, 1, 1), 748, new BigDecimal("1000.00000000000000"),
                new BigDecimal("691.19544377690121")));
    }

    @Test
    void withNoBusinessDayLeftTheUnitPriceEqualsTheFaceValueAtIssue() {
        Price oneBusinessDayLeft = priceOf(SecuritySnapshots.ltn2029(), LocalDate.of(2028, 12, 29), "0.1325");
        Price noBusinessDayLeft = priceOf(SecuritySnapshots.ltn2029(), LocalDate.of(2028, 12, 30), "0.1325");

        assertThat(oneBusinessDayLeft.unitPrice().toPlainString()).isEqualTo("999.506361");
        assertThat(oneBusinessDayLeft.reading()).isEqualTo(PriceReading.DISCOUNT);
        assertThat(noBusinessDayLeft.unitPrice().toPlainString()).isEqualTo("1000.000000");
        assertThat(noBusinessDayLeft.reading()).isEqualTo(PriceReading.AT_PAR);
    }

    @Test
    void equalRatesUnderTheSameConventionGiveAPriceAtPar() {
        Price atIssue = priceOf(SecuritySnapshots.fixedRateBond(), BOND_START, "0.21");
        Price halfway = priceOf(SecuritySnapshots.fixedRateBond(), BOND_AFTER_180_DAYS, "0.21");

        assertThat(atIssue.unitPrice().toPlainString()).isEqualTo("1000.000000");
        assertThat(atIssue.parUnitPrice().toPlainString()).isEqualTo("1000.000000");
        assertThat(atIssue.reading()).isEqualTo(PriceReading.AT_PAR);
        assertThat(halfway.unitPrice().toPlainString()).isEqualTo("1100.000000");
        assertThat(halfway.parUnitPrice().toPlainString()).isEqualTo("1100.000000");
        assertThat(halfway.reading()).isEqualTo(PriceReading.AT_PAR);
    }

    @Test
    void aMarketRateBelowTheContractualRateGivesAPremiumAndOneAboveItADiscount() {
        Price below = priceOf(SecuritySnapshots.fixedRateBond(), BOND_START, "0.10");
        Price above = priceOf(SecuritySnapshots.fixedRateBond(), BOND_AFTER_180_DAYS, "0.25");

        assertThat(below.unitPrice().toPlainString()).isEqualTo("1100.000000");
        assertThat(below.reading()).isEqualTo(PriceReading.PREMIUM);
        assertThat(above.unitPrice().toPlainString()).isEqualTo("1082.256901");
        assertThat(above.reading()).isEqualTo(PriceReading.DISCOUNT);
    }

    @Test
    void aNegativeMarketRateIsValid() {
        Price price = priceOf(SecuritySnapshots.fixedRateBond(), BOND_START, "-0.05");

        assertThat(price.unitPrice().toPlainString()).isEqualTo("1273.684210");
        assertThat(price.reading()).isEqualTo(PriceReading.PREMIUM);
    }

    @Test
    void theUnitPriceAddsThePresentValuesAlreadyCut() {
        SecuritySnapshots bond = SecuritySnapshots.fixedRateBond()
                .withAmortization(BOND_AFTER_180_DAYS, "0.5", AmortizationBase.OUTSTANDING_FACE_VALUE)
                .withEvent(BOND_AFTER_180_DAYS, EventType.INTEREST_PAYMENT);

        Price price = priceOf(bond, BOND_START, "0.21");

        assertThat(price.paymentSchedule()).extracting(payment -> payment.presentValue().toPlainString())
                .containsExactly("545.45454545454545", "454.54545454545454");
        assertThat(price.unitPrice().toPlainString()).isEqualTo("999.999999");
        assertThat(price.reading()).isEqualTo(PriceReading.DISCOUNT);
    }

    @Test
    void theUnitPriceCountsOnlyThePaymentsAfterTheCalculationDate() {
        SecuritySnapshots bond = SecuritySnapshots.fixedRateBond()
                .withAmortization(BOND_AFTER_180_DAYS, "0.5", AmortizationBase.OUTSTANDING_FACE_VALUE)
                .withEvent(BOND_AFTER_180_DAYS, EventType.INTEREST_PAYMENT);

        Price price = priceOf(bond, BOND_AFTER_180_DAYS, "0.21");

        assertThat(price.paymentSchedule()).extracting(Payment::paymentDate).isEqualTo(List.of(LocalDate.of(2026, 12, 27)));
        assertThat(price.unitPrice().toPlainString()).isEqualTo("500.000000");
        assertThat(price.parUnitPrice().toPlainString()).isEqualTo("500.000000");
    }
}
