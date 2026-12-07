package dev.liaskarllate.finmathly.registry.modality;

import static dev.liaskarllate.finmathly.registry.api.Enums.sameName;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import dev.liaskarllate.finmathly.registry.api.model.CategoryDto;
import dev.liaskarllate.finmathly.registry.api.model.ContractualRateDayCountConventionDto;
import dev.liaskarllate.finmathly.registry.api.model.CutRuleDto;
import dev.liaskarllate.finmathly.registry.api.model.IndexFactorApplicationDto;
import dev.liaskarllate.finmathly.registry.api.model.MarketRateDayCountConventionDto;
import dev.liaskarllate.finmathly.registry.api.model.ModalityDto;
import dev.liaskarllate.finmathly.registry.api.model.ModalityInputDto;

class ModalityDtosTest {

    static Stream<Modality> modalities() {
        return Stream.of(Modalities.ntnB(), Modalities.ltn(), Modalities.ntnF(), Modalities.diDebenture());
    }

    @ParameterizedTest
    @MethodSource("modalities")
    void theRulesOfAModalityAreTheSameAfterTheTripThroughItsBody(Modality modality) {
        ModalityDto body = ModalityDtos.bodyOf(modality, false);

        ModalityInputDto input = new ModalityInputDto()
                .code(body.getCode())
                .name(body.getName())
                .category(body.getCategory())
                .indexFactorApplication(body.getIndexFactorApplication())
                .hasContractualRate(body.getHasContractualRate())
                .contractualRateDayCountConvention(body.getContractualRateDayCountConvention())
                .marketRateDayCountConvention(body.getMarketRateDayCountConvention())
                .inputDecimalPlaces(body.getInputDecimalPlaces())
                .intermediateCutRule(body.getIntermediateCutRule())
                .intermediateDecimalPlaces(body.getIntermediateDecimalPlaces())
                .outputCutRule(body.getOutputCutRule())
                .outputDecimalPlaces(body.getOutputDecimalPlaces())
                .allowsInterestPayment(body.getAllowsInterestPayment())
                .allowsAmortization(body.getAllowsAmortization())
                .allowsInterestCapitalization(body.getAllowsInterestCapitalization());

        assertThat(ModalityDtos.rulesOf(input)).isEqualTo(modality.getRules());
    }

    @Test
    void everyValueThatTheContractAllowsHasItsTwinInTheDomain() {
        assertThat(CategoryDto.values()).allSatisfy(value -> assertThat(sameName(Category.class, value)).isNotNull());
        assertThat(IndexFactorApplicationDto.values())
                .allSatisfy(value -> assertThat(sameName(IndexFactorApplication.class, value)).isNotNull());
        assertThat(CutRuleDto.values()).allSatisfy(value -> assertThat(sameName(CutRule.class, value)).isNotNull());
        assertThat(MarketRateDayCountConventionDto.values())
                .allSatisfy(value -> assertThat(sameName(DaysOverFixedBase.class, value)).isNotNull());
        assertThat(ContractualRateDayCountConventionDto.values())
                .allSatisfy(value -> assertThat(DayCountConvention.named(value.name())).isNotNull());
    }

    @Test
    void everyValueOfTheDomainHasItsTwinInTheContract() {
        assertThat(Category.values()).allSatisfy(value -> assertThat(sameName(CategoryDto.class, value)).isNotNull());
        assertThat(IndexFactorApplication.values())
                .allSatisfy(value -> assertThat(sameName(IndexFactorApplicationDto.class, value)).isNotNull());
        assertThat(CutRule.values()).allSatisfy(value -> assertThat(sameName(CutRuleDto.class, value)).isNotNull());
        assertThat(DaysOverFixedBase.values()).allSatisfy(value -> {
            assertThat(sameName(MarketRateDayCountConventionDto.class, value)).isNotNull();
            assertThat(sameName(ContractualRateDayCountConventionDto.class, value)).isNotNull();
        });
        assertThat(DaysOverPeriodBase.values())
                .allSatisfy(value -> assertThat(sameName(ContractualRateDayCountConventionDto.class, value)).isNotNull());
    }
}
