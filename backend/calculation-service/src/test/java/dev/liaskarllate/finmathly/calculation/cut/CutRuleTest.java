package dev.liaskarllate.finmathly.calculation.cut;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class CutRuleTest {

    private static BigDecimal decimal(String value) {
        return new BigDecimal(value);
    }

    @Test
    void roundingKeepsTheNearestValue() {
        assertThat(CutRule.ROUND.cut(decimal("2.6789"), 2)).isEqualTo(decimal("2.68"));
        assertThat(CutRule.ROUND.cut(decimal("2.6749"), 2)).isEqualTo(decimal("2.67"));
    }

    @Test
    void roundingBreaksATieWithTheValueFartherFromZero() {
        assertThat(CutRule.ROUND.cut(decimal("2.675"), 2)).isEqualTo(decimal("2.68"));
        assertThat(CutRule.ROUND.cut(decimal("2.665"), 2)).isEqualTo(decimal("2.67"));
        assertThat(CutRule.ROUND.cut(decimal("-2.675"), 2)).isEqualTo(decimal("-2.68"));
    }

    @Test
    void truncationDropsTheExtraPlaces() {
        assertThat(CutRule.TRUNCATE.cut(decimal("2.6789"), 2)).isEqualTo(decimal("2.67"));
        assertThat(CutRule.TRUNCATE.cut(decimal("-2.6789"), 2)).isEqualTo(decimal("-2.67"));
    }

    @Test
    void aCutValueCarriesAllThePlacesOfItsRuleCompletedWithZeros() {
        assertThat(CutRule.TRUNCATE.cut(decimal("1004.57"), 6).toPlainString()).isEqualTo("1004.570000");
        assertThat(CutRule.ROUND.cut(decimal("1004.57"), 6).toPlainString()).isEqualTo("1004.570000");
    }

    @Test
    void aValueLeftUncutKeepsThePlacesItHas() {
        assertThat(CutRule.NONE.cut(decimal("0.105"), null)).isEqualTo(decimal("0.105"));
        assertThat(CutRule.NONE.cut(decimal("1.048808848170151546991453513679938"), null))
                .isEqualTo(decimal("1.048808848170151546991453513679938"));
    }

    @Test
    void aRuleWithFewPlacesCanCutASmallValueToZero() {
        assertThat(CutRule.TRUNCATE.cut(decimal("0.98"), 0)).isEqualTo(decimal("0"));
    }

    @Test
    void theRateFactorOfASemiannualCouponOfTenPerCentTruncatedAtFourteenPlaces() {
        BigDecimal squareRootOfOnePointOne = decimal("1.048808848170151546991453513679938");

        BigDecimal rateFactor = CutRule.TRUNCATE.cut(squareRootOfOnePointOne, 14);
        BigDecimal coupon = CutRule.TRUNCATE.cut(decimal("1000").multiply(rateFactor.subtract(BigDecimal.ONE)), 14);

        assertThat(rateFactor.toPlainString()).isEqualTo("1.04880884817015");
        assertThat(coupon.toPlainString()).isEqualTo("48.80884817015000");
    }
}
