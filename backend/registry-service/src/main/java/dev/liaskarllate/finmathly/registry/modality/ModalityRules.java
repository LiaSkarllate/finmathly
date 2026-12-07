package dev.liaskarllate.finmathly.registry.modality;

/**
 * The rules that a modality sets for its securities. A rule that does not
 * apply is null.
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
}
