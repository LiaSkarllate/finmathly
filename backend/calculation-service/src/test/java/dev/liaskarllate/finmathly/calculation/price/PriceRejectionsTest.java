package dev.liaskarllate.finmathly.calculation.price;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.assertj.core.api.Assertions.entry;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.calculation.index.InMemoryIndexValueReader;
import dev.liaskarllate.finmathly.calculation.index.IndexFactorCalculators;
import dev.liaskarllate.finmathly.calculation.index.IndexValueType;
import dev.liaskarllate.finmathly.calculation.rejection.NotCalculableException;
import dev.liaskarllate.finmathly.calculation.security.AmortizationBase;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshots;

class PriceRejectionsTest {

    private static final LocalDate MARCH = LocalDate.of(2026, 3, 15);

    private final InMemoryIndexValueReader ipca = new InMemoryIndexValueReader(SecuritySnapshots.IPCA, IndexValueType.MONTHLY_INDEX_NUMBER)
            .with("2025-12-01", "1000")
            .with("2026-01-01", "1010");

    private NotCalculableException rejectionOf(SecuritySnapshots security, LocalDate calculationDate, String marketRate) {
        return rejectionOf(security, ipca, calculationDate, marketRate);
    }

    private static NotCalculableException rejectionOf(SecuritySnapshots security, InMemoryIndexValueReader values, LocalDate calculationDate,
            String marketRate) {
        PriceCalculator calculator = new PriceCalculator(IndexFactorCalculators.readingFrom(values));
        BigDecimal rate = marketRate == null ? null : new BigDecimal(marketRate);

        return catchThrowableOfType(NotCalculableException.class, () -> calculator.calculate(security.build(), calculationDate, rate));
    }

    @Test
    void rejectsACalculationDateBeforeTheIssueDate() {
        NotCalculableException rejection = rejectionOf(SecuritySnapshots.ntnF2029(), LocalDate.of(2026, 1, 1), "0.10");

        assertThat(rejection.getType()).isEqualTo("calculation-date-before-issue");
        assertThat(rejection.getFields()).containsOnly(entry("issueDate", LocalDate.of(2026, 1, 2)), entry("securityCode", "NTN-F-010129"),
                entry("calculationDate", LocalDate.of(2026, 1, 1)));
    }

    @Test
    void rejectsACalculationDateBeforeTheCompoundingStartDate() {
        SecuritySnapshots issuedBeforeItCompounds = SecuritySnapshots.fixedRateBond().issuedOn(LocalDate.of(2025, 12, 1));

        NotCalculableException rejection = rejectionOf(issuedBeforeItCompounds, LocalDate.of(2025, 12, 31), null);

        assertThat(rejection.getType()).isEqualTo("calculation-date-before-compounding-start");
        assertThat(rejection.getFields()).containsEntry("compoundingStartDate", LocalDate.of(2026, 1, 1));
    }

    @Test
    void rejectsACalculationDateOnOrAfterTheMaturityDate() {
        NotCalculableException onMaturity = rejectionOf(SecuritySnapshots.ntnF2029(), LocalDate.of(2029, 1, 1), "0.10");
        NotCalculableException afterMaturity = rejectionOf(SecuritySnapshots.ntnF2029(), LocalDate.of(2029, 1, 2), null);

        assertThat(onMaturity.getType()).isEqualTo("calculation-date-not-before-maturity");
        assertThat(onMaturity.getFields()).containsEntry("maturityDate", LocalDate.of(2029, 1, 1));
        assertThat(afterMaturity.getType()).isEqualTo("calculation-date-not-before-maturity");
    }

    @Test
    void rejectsADateThatIsNotAMonthlyAnniversaryAndNamesTheAnniversariesNextToIt() {
        NotCalculableException rejection = rejectionOf(SecuritySnapshots.inflationBond(), LocalDate.of(2026, 3, 20), null);

        assertThat(rejection.getType()).isEqualTo("calculation-date-not-monthly-anniversary");
        assertThat(rejection.getFields()).containsOnly(entry("date", LocalDate.of(2026, 3, 20)),
                entry("monthCountStartDate", LocalDate.of(2026, 1, 15)), entry("indexCode", "IPCA"),
                entry("previousAnniversary", MARCH), entry("nextAnniversary", LocalDate.of(2026, 4, 15)),
                entry("securityCode", "INFLATION-150726"), entry("calculationDate", LocalDate.of(2026, 3, 20)));
    }

    @Test
    void anAnniversaryOutsideTheTermOfTheSecurityIsNotNamed() {
        NotCalculableException beforeMaturity = rejectionOf(SecuritySnapshots.inflationBond(), LocalDate.of(2026, 6, 20), null);
        NotCalculableException onTheIssueDate = rejectionOf(SecuritySnapshots.ntnB2031(), LocalDate.of(2026, 1, 14), null);

        assertThat(beforeMaturity.getFields()).containsEntry("previousAnniversary", LocalDate.of(2026, 6, 15))
                .containsEntry("nextAnniversary", null);
        assertThat(onTheIssueDate.getFields()).containsEntry("previousAnniversary", null)
                .containsEntry("nextAnniversary", LocalDate.of(2026, 1, 15));
    }

    @Test
    void rejectsAMarketRateForASecurityThatIsNotFixedRate() {
        NotCalculableException rejection = rejectionOf(SecuritySnapshots.inflationBond(), MARCH, "0.10");

        assertThat(rejection.getType()).isEqualTo("market-rate-not-allowed");
        assertThat(rejection.getFields()).containsOnly(entry("modalityCode", "INFLATION-BOND"), entry("securityCode", "INFLATION-150726"),
                entry("calculationDate", MARCH));
    }

    @Test
    void rejectsAMarketRateOfMinusOneOrLess() {
        assertThat(rejectionOf(SecuritySnapshots.ntnF2029(), LocalDate.of(2026, 1, 2), "-1").getType()).isEqualTo("market-rate-too-low");
        assertThat(rejectionOf(SecuritySnapshots.ntnF2029(), LocalDate.of(2026, 1, 2), "-1.5").getType()).isEqualTo("market-rate-too-low");
        assertThat(rejectionOf(SecuritySnapshots.ntnF2029(), LocalDate.of(2026, 1, 2), "-0.5")).isNull();
    }

    @Test
    void rejectsAMarketRateWithMoreDecimalPlacesThanTheInputLimit() {
        NotCalculableException rejection = rejectionOf(SecuritySnapshots.ntnF2029(), LocalDate.of(2026, 1, 2), "0.123456789");

        assertThat(rejection.getType()).isEqualTo("market-rate-too-many-decimal-places");
        assertThat(rejection.getFields()).containsEntry("inputDecimalPlaces", 8);
        assertThat(rejectionOf(SecuritySnapshots.ntnF2029(), LocalDate.of(2026, 1, 2), "0.12345678")).isNull();
        assertThat(rejectionOf(SecuritySnapshots.ntnF2029().withInputLimit(null), LocalDate.of(2026, 1, 2), "0.123456789")).isNull();
    }

    @Test
    void rejectsARequestWithoutAMarketRateForASecurityWithoutAParUnitPrice() {
        NotCalculableException rejection = rejectionOf(SecuritySnapshots.ltn2029(), LocalDate.of(2026, 1, 2), null);

        assertThat(rejection.getType()).isEqualTo("par-unit-price-not-available");
        assertThat(rejection.getFields()).containsOnly(entry("modalityCode", "LTN"), entry("securityCode", "LTN-010129"),
                entry("calculationDate", LocalDate.of(2026, 1, 2)));
    }

    @Test
    void theCalculationDateIsCheckedBeforeTheMarketRate() {
        assertThat(rejectionOf(SecuritySnapshots.inflationBond(), LocalDate.of(2026, 7, 15), "-2").getType())
                .isEqualTo("calculation-date-not-before-maturity");
        assertThat(rejectionOf(SecuritySnapshots.inflationBond(), LocalDate.of(2026, 3, 20), "-2").getType())
                .isEqualTo("calculation-date-not-monthly-anniversary");
        assertThat(rejectionOf(SecuritySnapshots.inflationBond(), MARCH, "-2").getType()).isEqualTo("market-rate-not-allowed");
    }

    @Test
    void aMissingIndexValueNamesTheIndexTheSecurityAndTheLatestUsableDate() {
        NotCalculableException rejection = rejectionOf(SecuritySnapshots.inflationBond(), MARCH, null);

        assertThat(rejection.getType()).isEqualTo("index-value-missing");
        assertThat(rejection.getFields()).containsOnly(entry("indexCode", "IPCA"), entry("missingReferenceDate", LocalDate.of(2026, 2, 1)),
                entry("date", MARCH), entry("latestReferenceDate", LocalDate.of(2026, 1, 1)),
                entry("latestUsableDate", LocalDate.of(2026, 2, 15)), entry("securityCode", "INFLATION-150726"),
                entry("calculationDate", MARCH));
    }

    @Test
    void aLatestUsableDateOutsideTheTermOfTheSecurityIsNotNamed() {
        InMemoryIndexValueReader untilFebruary2001 = new InMemoryIndexValueReader(SecuritySnapshots.IPCA, IndexValueType.MONTHLY_INDEX_NUMBER);
        for (LocalDate month = LocalDate.of(2000, 6, 1); month.isBefore(LocalDate.of(2001, 3, 1)); month = month.plusMonths(1)) {
            untilFebruary2001.with(month.toString(), "1000");
        }

        NotCalculableException rejection = rejectionOf(SecuritySnapshots.ntnB2031(), untilFebruary2001, LocalDate.of(2026, 1, 15), null);

        assertThat(rejection.getType()).isEqualTo("index-value-missing");
        assertThat(rejection.getFields()).containsEntry("missingReferenceDate", LocalDate.of(2001, 3, 1))
                .containsEntry("latestReferenceDate", LocalDate.of(2001, 2, 1))
                .containsEntry("latestUsableDate", null);
    }

    @Test
    void aRejectionOfTheScheduleNamesTheSecurity() {
        SecuritySnapshots bond = SecuritySnapshots.fixedRateBond()
                .withContractualRate("-0.9975")
                .withAmortization(LocalDate.of(2026, 6, 30), "0.9", AmortizationBase.FACE_VALUE_AT_ISSUE);

        NotCalculableException rejection = rejectionOf(bond, LocalDate.of(2026, 1, 1), "0.10");

        assertThat(rejection.getType()).isEqualTo("debt-negative");
        assertThat(rejection.getFields()).containsOnly(entry("eventDate", LocalDate.of(2026, 6, 30)), entry("securityCode", "BOND-271226"),
                entry("calculationDate", LocalDate.of(2026, 1, 1)));
    }

    @Test
    void aSecurityInsideItsTermAtAValidMarketRateIsNotRejected() {
        PriceCalculator calculator = new PriceCalculator(IndexFactorCalculators.readingFrom(ipca));

        assertThatCode(() -> calculator.calculate(SecuritySnapshots.ntnF2029().build(), LocalDate.of(2028, 12, 31), new BigDecimal("0.10")))
                .doesNotThrowAnyException();
    }
}
