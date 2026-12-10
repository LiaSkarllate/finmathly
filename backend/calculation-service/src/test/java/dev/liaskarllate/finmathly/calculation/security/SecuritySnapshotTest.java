package dev.liaskarllate.finmathly.calculation.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.calculation.cut.CutRule;
import dev.liaskarllate.finmathly.calculation.cut.IntermediateCut;

class SecuritySnapshotTest {

    @Test
    void theNtnBOfTheReadmeHoldsTenCouponsBeforeItsMaturity() {
        SecuritySnapshot ntnB = SecuritySnapshots.ntnB2031().build();

        assertThat(ntnB.events()).hasSize(10);
        assertThat(ntnB.events().getFirst()).isEqualTo(new Event(LocalDate.of(2026, 5, 15), EventType.INTEREST_PAYMENT, null));
        assertThat(ntnB.events().getLast().eventDate()).isEqualTo(LocalDate.of(2030, 11, 15));
        assertThat(ntnB.hasContractualRate()).isTrue();
    }

    @Test
    void aSecurityHasASourceOfInterestInItsContractualRateOrInAnIndexFactorOnTheRateFactor() {
        assertThat(SecuritySnapshots.ntnF2029().build().hasSourceOfInterest()).isTrue();
        assertThat(SecuritySnapshots.diBill().build().hasSourceOfInterest()).isTrue();
        assertThat(SecuritySnapshots.ltn2029().build().hasSourceOfInterest()).isFalse();
        assertThat(SecuritySnapshots.inflationNote().build().hasSourceOfInterest()).isFalse();
    }

    @Test
    void onlyAFixedRateSecurityWithoutAContractualRateHasNoParUnitPrice() {
        assertThat(SecuritySnapshots.ltn2029().build().hasParUnitPrice()).isFalse();
        assertThat(SecuritySnapshots.ntnF2029().build().hasParUnitPrice()).isTrue();
        assertThat(SecuritySnapshots.diBill().build().hasParUnitPrice()).isTrue();
        assertThat(SecuritySnapshots.inflationNote().build().hasParUnitPrice()).isTrue();
    }

    @Test
    void aCalculationDateIsNeverBeforeTheIssueOrTheCompoundingStartAndAlwaysBeforeTheMaturity() {
        SecuritySnapshot ntnF = SecuritySnapshots.ntnF2029().build();
        SecuritySnapshot issuedBeforeItCompounds = SecuritySnapshots.fixedRateBond().issuedOn(LocalDate.of(2025, 12, 1)).build();

        assertThat(ntnF.allowsCalculationOn(LocalDate.of(2026, 1, 1))).isFalse();
        assertThat(ntnF.allowsCalculationOn(LocalDate.of(2026, 1, 2))).isTrue();
        assertThat(ntnF.allowsCalculationOn(LocalDate.of(2028, 12, 31))).isTrue();
        assertThat(ntnF.allowsCalculationOn(LocalDate.of(2029, 1, 1))).isFalse();
        assertThat(issuedBeforeItCompounds.allowsCalculationOn(LocalDate.of(2025, 12, 31))).isFalse();
        assertThat(issuedBeforeItCompounds.allowsCalculationOn(LocalDate.of(2026, 1, 1))).isTrue();
    }

    @Test
    void theIntermediateCutCarriesTheRuleThePlacesAndTheModality() {
        SecuritySnapshot ntnB = SecuritySnapshots.ntnB2031().build();

        assertThat(ntnB.intermediateCut()).isEqualTo(new IntermediateCut(CutRule.TRUNCATE, 14, "NTN-B"));
    }

    @Test
    void cutsAPriceByTheOutputCutRule() {
        SecuritySnapshot truncated = SecuritySnapshots.ntnB2031().build();
        SecuritySnapshot rounded = SecuritySnapshots.ntnB2031().cutBy(CutRule.TRUNCATE, 14, CutRule.ROUND, 2).build();
        SecuritySnapshot uncut = SecuritySnapshots.ntnB2031().cutBy(CutRule.NONE, null, CutRule.NONE, null).build();
        BigDecimal price = new BigDecimal("1004.5678919");

        assertThat(truncated.cutByOutputRule(price).toPlainString()).isEqualTo("1004.567891");
        assertThat(rounded.cutByOutputRule(price).toPlainString()).isEqualTo("1004.57");
        assertThat(uncut.cutByOutputRule(price)).isEqualTo(price);
    }
}
