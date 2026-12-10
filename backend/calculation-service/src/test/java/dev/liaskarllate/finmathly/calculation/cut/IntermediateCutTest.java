package dev.liaskarllate.finmathly.calculation.cut;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.calculation.rejection.NotCalculableException;

class IntermediateCutTest {

    private final IntermediateCut truncatedAtNoPlace = new IntermediateCut(CutRule.TRUNCATE, 0, "LTN");

    @Test
    void cutsAValueByItsRuleAtItsPlaces() {
        IntermediateCut truncatedAtFourteenPlaces = new IntermediateCut(CutRule.TRUNCATE, 14, "NTN-F");

        assertThat(truncatedAtFourteenPlaces.apply(new BigDecimal("0.5")).toPlainString()).isEqualTo("0.50000000000000");
        assertThat(new IntermediateCut(CutRule.NONE, null, "LTN").apply(new BigDecimal("0.5"))).isEqualTo(new BigDecimal("0.5"));
    }

    @Test
    void aDivisorThatIsNotZeroPasses() {
        BigDecimal factor = truncatedAtNoPlace.apply(new BigDecimal("1.02"));

        assertThat(truncatedAtNoPlace.requireNotCutToZero(factor)).isSameAs(factor);
    }

    @Test
    void rejectsADivisorCutToZero() {
        BigDecimal factor = truncatedAtNoPlace.apply(new BigDecimal("0.98"));

        assertThatThrownBy(() -> truncatedAtNoPlace.requireNotCutToZero(factor))
                .isInstanceOfSatisfying(NotCalculableException.class, rejection -> {
                    assertThat(rejection.getType()).isEqualTo("divisor-cut-to-zero");
                    assertThat(rejection.getFields()).containsOnly(entry("modalityCode", "LTN"), entry("intermediateDecimalPlaces", 0));
                    assertThat(rejection).hasMessageContaining("Please move the security to a modality with more");
                });
    }
}
