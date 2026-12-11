package dev.liaskarllate.finmathly.registry.modality;

import java.util.Map;

import dev.liaskarllate.finmathly.registry.rule.BrokenRuleException;

/**
 * A rule that does not apply is null. Rules that contradict each other cannot
 * be built: the constructor rejects them and names the field that breaks the
 * rule.
 */
public record ModalityRules(
        Category category,
        IndexFactorApplication indexFactorApplication,
        boolean hasContractualRate,
        DayCountConvention contractualRateDayCountConvention,
        DaysOverFixedBase marketRateDayCountConvention,
        Integer inputDecimalPlaces,
        CutRule intermediateCutRule,
        Integer intermediateDecimalPlaces,
        CutRule outputCutRule,
        Integer outputDecimalPlaces,
        boolean allowsInterestPayment,
        boolean allowsAmortization,
        boolean allowsInterestCapitalization) {

    public ModalityRules {
        boolean fixedRate = category == Category.FIXED_RATE;

        require((indexFactorApplication == null) == fixedRate, "indexFactorApplication",
                "A floating-rate or hybrid modality says where its index factor applies, and a fixed-rate one has no index");
        require(category != Category.FLOATING_RATE || !hasContractualRate, "hasContractualRate",
                "A floating-rate modality has no contractual rate");
        require(category != Category.HYBRID || hasContractualRate, "hasContractualRate",
                "A hybrid modality has a contractual rate");
        require((contractualRateDayCountConvention != null) == hasContractualRate, "contractualRateDayCountConvention",
                "A modality has a day count convention of the contractual rate if, and only if, it has a contractual rate");
        require((marketRateDayCountConvention != null) == fixedRate, "marketRateDayCountConvention",
                "Only a fixed-rate modality has a unit price (PU), so only it has a day count convention of the market rate");
        require((intermediateDecimalPlaces != null) == (intermediateCutRule != CutRule.NONE), "intermediateDecimalPlaces",
                "The intermediate cut rule has decimal places if, and only if, it cuts");
        require((outputDecimalPlaces != null) == (outputCutRule != CutRule.NONE), "outputDecimalPlaces",
                "The output cut rule has decimal places if, and only if, it cuts");

        boolean hasSourceOfInterest = hasContractualRate || indexFactorApplication == IndexFactorApplication.RATE_FACTOR;
        require(hasSourceOfInterest || !allowsInterestPayment, "allowsInterestPayment",
                "A modality without a source of interest has no interest to pay");
        require(hasSourceOfInterest || !allowsInterestCapitalization, "allowsInterestCapitalization",
                "A modality without a source of interest has no interest to capitalize");
        require(!fixedRate || hasContractualRate || !allowsAmortization, "allowsAmortization",
                "A fixed-rate modality without a contractual rate has no contractual remuneration, "
                        + "so its securities repay their face value at issue only at maturity");
    }

    private static void require(boolean consistent, String field, String reason) {
        if (!consistent) {
            throw new BrokenRuleException("modality-rule-inconsistent",
                    "The rules of the modality contradict each other in the field " + field + ". " + reason
                            + ". Please correct them.",
                    Map.of("field", field));
        }
    }
}
