package dev.liaskarllate.finmathly.calculation.price;

import java.util.function.Function;

import org.springframework.lang.Nullable;

import dev.liaskarllate.finmathly.calculation.api.Enums;
import dev.liaskarllate.finmathly.calculation.api.model.CalculableSecurityDto;
import dev.liaskarllate.finmathly.calculation.api.model.CalculableSecurityIndexDto;
import dev.liaskarllate.finmathly.calculation.api.model.CalculableSecurityModalityDto;
import dev.liaskarllate.finmathly.calculation.api.model.CategoryDto;
import dev.liaskarllate.finmathly.calculation.api.model.ContractualRateDayCountConventionDto;
import dev.liaskarllate.finmathly.calculation.api.model.CutRuleDto;
import dev.liaskarllate.finmathly.calculation.api.model.IndexFactorApplicationDto;
import dev.liaskarllate.finmathly.calculation.api.model.IndexValueTypeDto;
import dev.liaskarllate.finmathly.calculation.api.model.MarketRateDayCountConventionDto;
import dev.liaskarllate.finmathly.calculation.api.model.ParUnitPriceComponentsDto;
import dev.liaskarllate.finmathly.calculation.api.model.PaymentDto;
import dev.liaskarllate.finmathly.calculation.api.model.PriceResultDto;
import dev.liaskarllate.finmathly.calculation.daycount.DayCountConvention;
import dev.liaskarllate.finmathly.calculation.security.CalculableSecurity;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshot;

final class PriceDtos {

    private PriceDtos() {
    }

    static PriceResultDto bodyOf(PriceResult result) {
        SecuritySnapshot security = result.security();
        Price price = result.price();

        return new PriceResultDto(security.securityId(), security.code(), security.version(), result.calculationDate(),
                result.marketRate(), price.unitPrice(), price.parUnitPrice(),
                Enums.sameName(PriceResultDto.ReadingEnum.class, price.reading()),
                price.paymentSchedule().stream().map(PriceDtos::bodyOf).toList(),
                price.parUnitPriceComponents() == null ? null : bodyOf(price.parUnitPriceComponents()),
                Enums.sameName(IndexFactorApplicationDto.class, security.indexFactorApplication()),
                named(MarketRateDayCountConventionDto::fromValue, result.marketRateDayCountConvention()),
                result.calculatedAt());
    }

    private static PaymentDto bodyOf(Payment payment) {
        return new PaymentDto(payment.paymentDate(), Math.toIntExact(payment.days()), payment.payment(), payment.presentValue());
    }

    private static ParUnitPriceComponentsDto bodyOf(ParUnitPriceComponents components) {
        return new ParUnitPriceComponentsDto(components.outstandingFaceValue(), components.indexPercentage(),
                components.adjustmentStartDate(), components.adjustmentFactor(), components.adjustedFaceValue(),
                components.interestPeriodStartDate(), days(components.businessDaysSincePeriodStart()),
                days(components.calendarDaysSincePeriodStart()), days(components.businessDaysInPeriod()), components.termInYears(),
                components.contractualRate(), components.rateFactor(), components.indexFactor(), components.compoundingFactor(),
                components.keptInterest());
    }

    static CalculableSecurityDto bodyOf(CalculableSecurity calculable) {
        SecuritySnapshot security = calculable.snapshot();
        CalculableSecurityModalityDto modality = new CalculableSecurityModalityDto(
                Enums.sameName(CategoryDto.class, security.category()),
                Enums.sameName(IndexFactorApplicationDto.class, security.indexFactorApplication()),
                security.hasContractualRate(),
                named(ContractualRateDayCountConventionDto::fromValue, security.contractualRateDayCountConvention()),
                named(MarketRateDayCountConventionDto::fromValue, security.marketRateDayCountConvention()),
                security.inputDecimalPlaces(),
                Enums.sameName(CutRuleDto.class, security.intermediateCutRule()),
                security.intermediateDecimalPlaces(),
                Enums.sameName(CutRuleDto.class, security.outputCutRule()),
                security.outputDecimalPlaces(),
                security.modalityCode());
        CalculableSecurityIndexDto index = security.indexId() == null ? null
                : new CalculableSecurityIndexDto(security.indexId(), security.indexCode(),
                        Enums.sameName(IndexValueTypeDto.class, security.indexValueType()), calculable.latestReferenceDate());

        return new CalculableSecurityDto(security.securityId(), security.code(), security.name(), security.version(),
                security.maturityDate(), security.contractualRate(), security.indexPercentage(), modality, index);
    }

    // A day count convention is one of two types, so it meets the enumeration of the contract by its name.
    @Nullable
    private static <E> E named(Function<String, E> ofTheContract, @Nullable DayCountConvention convention) {
        return convention == null ? null : ofTheContract.apply(convention.name());
    }

    @Nullable
    private static Integer days(@Nullable Long count) {
        return count == null ? null : Math.toIntExact(count);
    }
}
