package dev.liaskarllate.finmathly.registry.modality;

import static dev.liaskarllate.finmathly.registry.api.Enums.sameName;

import dev.liaskarllate.finmathly.registry.api.model.CategoryDto;
import dev.liaskarllate.finmathly.registry.api.model.ContractualRateDayCountConventionDto;
import dev.liaskarllate.finmathly.registry.api.model.CutRuleDto;
import dev.liaskarllate.finmathly.registry.api.model.IndexFactorApplicationDto;
import dev.liaskarllate.finmathly.registry.api.model.MarketRateDayCountConventionDto;
import dev.liaskarllate.finmathly.registry.api.model.ModalityDto;
import dev.liaskarllate.finmathly.registry.api.model.ModalityInputDto;
import dev.liaskarllate.finmathly.registry.api.model.ModalitySummaryDto;

final class ModalityDtos {

    private ModalityDtos() {
    }

    static ModalityRules rulesOf(ModalityInputDto input) {
        ContractualRateDayCountConventionDto contractualRateConvention = input.getContractualRateDayCountConvention();

        return new ModalityRules(
                sameName(Category.class, input.getCategory()),
                sameName(IndexFactorApplication.class, input.getIndexFactorApplication()),
                input.getHasContractualRate(),
                contractualRateConvention == null ? null : DayCountConvention.named(contractualRateConvention.name()),
                sameName(DaysOverFixedBase.class, input.getMarketRateDayCountConvention()),
                input.getInputDecimalPlaces(),
                sameName(CutRule.class, input.getIntermediateCutRule()),
                input.getIntermediateDecimalPlaces(),
                sameName(CutRule.class, input.getOutputCutRule()),
                input.getOutputDecimalPlaces(),
                input.getAllowsInterestPayment(),
                input.getAllowsAmortization(),
                input.getAllowsInterestCapitalization());
    }

    static ModalityDto bodyOf(Modality modality, boolean locked) {
        ModalityRules rules = modality.getRules();
        DayCountConvention contractualRateConvention = rules.contractualRateDayCountConvention();

        return new ModalityDto()
                .id(modality.getId())
                .version(modality.getVersion())
                .locked(locked)
                .code(modality.getCode())
                .name(modality.getName())
                .category(sameName(CategoryDto.class, rules.category()))
                .indexFactorApplication(sameName(IndexFactorApplicationDto.class, rules.indexFactorApplication()))
                .hasContractualRate(rules.hasContractualRate())
                .contractualRateDayCountConvention(contractualRateConvention == null ? null
                        : ContractualRateDayCountConventionDto.valueOf(contractualRateConvention.name()))
                .marketRateDayCountConvention(
                        sameName(MarketRateDayCountConventionDto.class, rules.marketRateDayCountConvention()))
                .inputDecimalPlaces(rules.inputDecimalPlaces())
                .intermediateCutRule(sameName(CutRuleDto.class, rules.intermediateCutRule()))
                .intermediateDecimalPlaces(rules.intermediateDecimalPlaces())
                .outputCutRule(sameName(CutRuleDto.class, rules.outputCutRule()))
                .outputDecimalPlaces(rules.outputDecimalPlaces())
                .allowsInterestPayment(rules.allowsInterestPayment())
                .allowsAmortization(rules.allowsAmortization())
                .allowsInterestCapitalization(rules.allowsInterestCapitalization())
                .createdAt(modality.getCreatedAt())
                .createdBy(modality.getCreatedBy())
                .updatedAt(modality.getUpdatedAt())
                .updatedBy(modality.getUpdatedBy());
    }

    static ModalitySummaryDto summaryOf(Modality modality) {
        return new ModalitySummaryDto(modality.getId(), modality.getCode(), modality.getName(),
                sameName(CategoryDto.class, modality.getRules().category()), modality.getUpdatedAt(), modality.getUpdatedBy());
    }
}
