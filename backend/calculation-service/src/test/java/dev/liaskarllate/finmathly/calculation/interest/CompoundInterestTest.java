package dev.liaskarllate.finmathly.calculation.interest;

import static dev.liaskarllate.finmathly.calculation.interest.CompoundInterest.compoundingFactor;
import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class CompoundInterestTest {

    @Test
    void theCompoundingFactorIsOnePlusTheRateRaisedToTheTerm() {
        assertThat(compoundingFactor(new BigDecimal("0.10"), new BigDecimal("2"))).isEqualByComparingTo("1.21");
        assertThat(compoundingFactor(new BigDecimal("0.10"), new BigDecimal("1.00000000000000"))).isEqualByComparingTo("1.1");
    }

    @Test
    void aFractionalTermKeeps34SignificantDigits() {
        assertThat(compoundingFactor(new BigDecimal("0.10"), new BigDecimal("0.5")))
                .isEqualTo(new BigDecimal("1.048808848170151546991453513679938"));
    }

    @Test
    void aTermOfZeroGivesAFactorOfOne() {
        assertThat(compoundingFactor(new BigDecimal("0.10"), BigDecimal.ZERO)).isEqualByComparingTo("1");
        assertThat(compoundingFactor(new BigDecimal("0.10"), new BigDecimal("0.00000000000000"))).isEqualByComparingTo("1");
    }

    @Test
    void aNegativeRateGreaterThanMinusOneGivesAFactorBelowOne() {
        assertThat(compoundingFactor(new BigDecimal("-0.19"), new BigDecimal("0.5"))).isEqualByComparingTo("0.9");
    }
}
