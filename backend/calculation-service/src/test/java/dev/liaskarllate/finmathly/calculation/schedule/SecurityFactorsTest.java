package dev.liaskarllate.finmathly.calculation.schedule;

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
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshots;

class SecurityFactorsTest {

    private static final LocalDate SEMESTER_START = LocalDate.of(2026, 1, 1);
    private static final LocalDate SEMESTER_END = LocalDate.of(2026, 7, 1);

    private final InMemoryIndexValueReader ipca = new InMemoryIndexValueReader(SecuritySnapshots.IPCA, IndexValueType.MONTHLY_INDEX_NUMBER)
            .with("2025-12-01", "1000")
            .with("2026-01-01", "1010")
            .with("2026-02-01", "1020.1");
    private final InMemoryIndexValueReader di = new InMemoryIndexValueReader(SecuritySnapshots.DI, IndexValueType.DAILY_RATE)
            .with("2026-04-16", "0.10")
            .with("2026-04-17", "0.12");

    private static SecurityFactors factorsOf(SecuritySnapshots security, InMemoryIndexValueReader values) {
        return new SecurityFactors(security.build(), IndexFactorCalculators.readingFrom(values));
    }

    @Test
    void theRateFactorOfASemiannualCouponOfTenPerCentTruncatedAtFourteenPlaces() {
        SecurityFactors ntnF = factorsOf(SecuritySnapshots.ntnF2029(), ipca);

        assertThat(ntnF.termInYears(SEMESTER_START, SEMESTER_END, SEMESTER_END).toPlainString()).isEqualTo("0.50000000000000");
        assertThat(ntnF.rateFactor(SEMESTER_START, SEMESTER_END, SEMESTER_END).toPlainString()).isEqualTo("1.04880884817015");
    }

    @Test
    void theRateFactorRunsFromTheStartOfTheInterestPeriod() {
        SecurityFactors bond = factorsOf(SecuritySnapshots.fixedRateBond(), ipca);
        LocalDate start = LocalDate.of(2026, 1, 1);

        assertThat(bond.rateFactor(start, start, LocalDate.of(2026, 12, 27)).toPlainString()).isEqualTo("1.00000000000000");
        assertThat(bond.rateFactor(start, LocalDate.of(2026, 6, 30), LocalDate.of(2026, 12, 27)).toPlainString()).isEqualTo("1.10000000000000");
        assertThat(bond.rateFactor(start, LocalDate.of(2026, 12, 27), LocalDate.of(2026, 12, 27)).toPlainString()).isEqualTo("1.21000000000000");
    }

    @Test
    void aSecurityWithoutAContractualRateHasARateFactorOfOne() {
        SecurityFactors ltn = factorsOf(SecuritySnapshots.ltn2029(), ipca);

        assertThat(ltn.rateFactor(LocalDate.of(2026, 1, 2), LocalDate.of(2027, 1, 4), LocalDate.of(2029, 1, 1)).toPlainString())
                .isEqualTo("1.00000000000000");
        assertThat(ltn.compoundingFactor(LocalDate.of(2026, 1, 2), LocalDate.of(2027, 1, 4), LocalDate.of(2029, 1, 1)).toPlainString())
                .isEqualTo("1.00000000000000");
    }

    @Test
    void aSecurityWithoutMonetaryAdjustmentHasAnAdjustmentFactorOfOne() {
        assertThat(factorsOf(SecuritySnapshots.ntnF2029(), ipca).adjustmentFactor(SEMESTER_END).toPlainString()).isEqualTo("1.00000000000000");
        assertThat(factorsOf(SecuritySnapshots.diDebenture(), di).adjustmentFactor(LocalDate.of(2026, 4, 20)).toPlainString())
                .isEqualTo("1.00000000000000");
    }

    @Test
    void theIndexFactorThatMultipliesTheFaceValueIsTheAdjustmentFactorFromTheAdjustmentStartDate() {
        SecurityFactors bond = factorsOf(SecuritySnapshots.inflationBond(), ipca);
        LocalDate start = LocalDate.of(2026, 1, 15);
        LocalDate march = LocalDate.of(2026, 3, 15);

        assertThat(bond.adjustmentFactor(march).toPlainString()).isEqualTo("1.02010000000000");
        assertThat(bond.compoundingFactor(start, march, LocalDate.of(2026, 7, 15))).isEqualTo(bond.rateFactor(start, march, LocalDate.of(2026, 7, 15)));
    }

    @Test
    void theIndexFactorThatMultipliesTheRateFactorEntersTheCompoundingFactor() {
        SecurityFactors debenture = factorsOf(SecuritySnapshots.diDebenture(), di);
        LocalDate start = LocalDate.of(2026, 4, 16);
        LocalDate monday = LocalDate.of(2026, 4, 20);
        LocalDate maturity = LocalDate.of(2029, 7, 15);

        assertThat(debenture.termInYears(start, monday, maturity).toPlainString()).isEqualTo("0.00793650793650");
        assertThat(debenture.rateFactor(start, monday, maturity).toPlainString()).isEqualTo("1.00015717605956");
        assertThat(debenture.indexFactor(start, monday).toPlainString()).isEqualTo("1.00082827483470");
        assertThat(debenture.compoundingFactor(start, monday, maturity).toPlainString()).isEqualTo("1.00098558107923");
    }

    @Test
    void aDateOffTheAnniversariesNamesTheIndexAndTheAnniversariesNextToItInsideTheTerm() {
        SecurityFactors bond = factorsOf(SecuritySnapshots.inflationBond(), ipca);

        assertThatThrownBy(() -> bond.adjustmentFactor(LocalDate.of(2026, 6, 20)))
                .isInstanceOfSatisfying(NotCalculableException.class, rejection -> assertThat(rejection.getFields())
                        .containsEntry("indexCode", "IPCA")
                        .containsEntry("previousAnniversary", LocalDate.of(2026, 6, 15))
                        .containsEntry("nextAnniversary", null));
    }

    @Test
    void aFactorLeftUncutKeepsTheWorkingPrecision() {
        SecurityFactors ntnF = factorsOf(SecuritySnapshots.ntnF2029()
                .cutBy(CutRule.NONE, null, CutRule.NONE, null), ipca);

        assertThat(ntnF.rateFactor(SEMESTER_START, SEMESTER_END, SEMESTER_END)).isEqualTo(new BigDecimal("1.048808848170151546991453513679938"));
    }
}
