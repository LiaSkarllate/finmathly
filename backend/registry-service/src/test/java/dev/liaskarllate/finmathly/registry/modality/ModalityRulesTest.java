package dev.liaskarllate.finmathly.registry.modality;

import static dev.liaskarllate.finmathly.registry.modality.Category.FIXED_RATE;
import static dev.liaskarllate.finmathly.registry.modality.Category.FLOATING_RATE;
import static dev.liaskarllate.finmathly.registry.modality.Category.HYBRID;
import static dev.liaskarllate.finmathly.registry.modality.CutRule.NONE;
import static dev.liaskarllate.finmathly.registry.modality.CutRule.TRUNCATE;
import static dev.liaskarllate.finmathly.registry.modality.DaysOverFixedBase.BUSINESS_252;
import static dev.liaskarllate.finmathly.registry.modality.IndexFactorApplication.OUTSTANDING_FACE_VALUE;
import static dev.liaskarllate.finmathly.registry.modality.IndexFactorApplication.RATE_FACTOR;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.registry.rule.BrokenRuleException;

class ModalityRulesTest {

    private static void assertInconsistentIn(String field, ThrowingCallable rules) {
        assertThatThrownBy(rules).isInstanceOfSatisfying(BrokenRuleException.class, broken -> {
            assertThat(broken.getType()).isEqualTo("modality-rule-inconsistent");
            assertThat(broken.getFields()).containsEntry("field", field);
            assertThat(broken).hasMessageContaining("Please");
        });
    }

    @Test
    void acceptsTheRulesOfRealModalities() {
        assertThatCode(() -> {
            Modalities.ntnB();
            Modalities.ltn();
        }).doesNotThrowAnyException();
    }

    @Test
    void aFixedRateModalityHasNoIndexFactorApplication() {
        assertInconsistentIn("indexFactorApplication", () -> new ModalityRules(FIXED_RATE, RATE_FACTOR, true,
                BUSINESS_252, BUSINESS_252, null, NONE, null, NONE, null, false, false, false));
    }

    @Test
    void aFloatingRateOrHybridModalitySaysWhereItsIndexFactorApplies() {
        assertInconsistentIn("indexFactorApplication", () -> new ModalityRules(HYBRID, null, true,
                BUSINESS_252, null, null, NONE, null, NONE, null, false, false, false));
    }

    @Test
    void aFloatingRateModalityHasNoContractualRate() {
        assertInconsistentIn("hasContractualRate", () -> new ModalityRules(FLOATING_RATE, RATE_FACTOR, true,
                BUSINESS_252, null, null, NONE, null, NONE, null, false, false, false));
    }

    @Test
    void aHybridModalityHasAContractualRate() {
        assertInconsistentIn("hasContractualRate", () -> new ModalityRules(HYBRID, RATE_FACTOR, false,
                null, null, null, NONE, null, NONE, null, false, false, false));
    }

    @Test
    void theConventionOfTheContractualRateIsPresentIfAndOnlyIfTheModalityHasAContractualRate() {
        assertInconsistentIn("contractualRateDayCountConvention", () -> new ModalityRules(FIXED_RATE, null, true,
                null, BUSINESS_252, null, NONE, null, NONE, null, false, false, false));
        assertInconsistentIn("contractualRateDayCountConvention", () -> new ModalityRules(FIXED_RATE, null, false,
                BUSINESS_252, BUSINESS_252, null, NONE, null, NONE, null, false, false, false));
    }

    @Test
    void theConventionOfTheMarketRateIsPresentIfAndOnlyIfTheModalityIsFixedRate() {
        assertInconsistentIn("marketRateDayCountConvention", () -> new ModalityRules(FIXED_RATE, null, false,
                null, null, null, NONE, null, NONE, null, false, false, false));
        assertInconsistentIn("marketRateDayCountConvention", () -> new ModalityRules(FLOATING_RATE, RATE_FACTOR, false,
                null, BUSINESS_252, null, NONE, null, NONE, null, false, false, false));
    }

    @Test
    void aCutRuleHasDecimalPlacesIfAndOnlyIfItCuts() {
        assertInconsistentIn("intermediateDecimalPlaces", () -> new ModalityRules(FIXED_RATE, null, false,
                null, BUSINESS_252, null, TRUNCATE, null, NONE, null, false, false, false));
        assertInconsistentIn("intermediateDecimalPlaces", () -> new ModalityRules(FIXED_RATE, null, false,
                null, BUSINESS_252, null, NONE, 14, NONE, null, false, false, false));
        assertInconsistentIn("outputDecimalPlaces", () -> new ModalityRules(FIXED_RATE, null, false,
                null, BUSINESS_252, null, NONE, null, TRUNCATE, null, false, false, false));
        assertInconsistentIn("outputDecimalPlaces", () -> new ModalityRules(FIXED_RATE, null, false,
                null, BUSINESS_252, null, NONE, null, NONE, 6, false, false, false));
    }

    @Test
    void aFixedRateModalityWithoutAContractualRateAllowsNoInterestPaymentAndNoInterestCapitalization() {
        assertInconsistentIn("allowsInterestPayment", () -> new ModalityRules(FIXED_RATE, null, false,
                null, BUSINESS_252, null, NONE, null, NONE, null, true, false, false));
        assertInconsistentIn("allowsInterestCapitalization", () -> new ModalityRules(FIXED_RATE, null, false,
                null, BUSINESS_252, null, NONE, null, NONE, null, false, false, true));
    }

    @Test
    void aFloatingRateModalityWhoseIndexFactorMultipliesTheOutstandingFaceValueAllowsNoInterestEvent() {
        assertInconsistentIn("allowsInterestPayment", () -> new ModalityRules(FLOATING_RATE, OUTSTANDING_FACE_VALUE, false,
                null, null, null, NONE, null, NONE, null, true, false, false));
    }

    @Test
    void anIndexFactorThatMultipliesTheRateFactorIsASourceOfInterestWithoutAContractualRate() {
        assertThatCode(() -> new ModalityRules(FLOATING_RATE, RATE_FACTOR, false,
                null, null, null, NONE, null, NONE, null, true, false, true)).doesNotThrowAnyException();
    }

    @Test
    void aFixedRateModalityWithoutAContractualRateAllowsNoAmortization() {
        assertInconsistentIn("allowsAmortization", () -> new ModalityRules(FIXED_RATE, null, false,
                null, BUSINESS_252, null, NONE, null, NONE, null, false, true, false));
    }

    @Test
    void aModalityWithoutASourceOfInterestButWithAnIndexStillAllowsAmortizations() {
        assertThatCode(() -> new ModalityRules(FLOATING_RATE, OUTSTANDING_FACE_VALUE, false,
                null, null, null, NONE, null, NONE, null, false, true, false)).doesNotThrowAnyException();
    }

    @Test
    void aModalityAllowsOnlyTheEventTypesOfItsRules() {
        Modality ntnB = Modalities.ntnB();

        assertThat(ntnB.allows(EventType.INTEREST_PAYMENT)).isTrue();
        assertThat(ntnB.allows(EventType.AMORTIZATION)).isFalse();
        assertThat(ntnB.allows(EventType.INTEREST_CAPITALIZATION)).isFalse();
    }
}
