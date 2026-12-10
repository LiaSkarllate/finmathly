package dev.liaskarllate.finmathly.calculation.index;

import static dev.liaskarllate.finmathly.calculation.interest.CompoundInterest.compoundingFactor;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

import org.springframework.stereotype.Component;

import dev.liaskarllate.finmathly.calculation.cut.IntermediateCut;
import dev.liaskarllate.finmathly.calculation.daycount.BusinessDayCounter;
import dev.liaskarllate.finmathly.calculation.daycount.DayCountConvention;
import dev.liaskarllate.finmathly.calculation.daycount.DayCounter;

@Component
class DailyRateCalculator implements IndexFactorCalculator {

    // A daily rate compounds per business day, out of the 252 in a year, whatever the modality says.
    private static final BigDecimal ONE_BUSINESS_DAY_IN_YEARS = DayCountConvention.divide(1, 252);

    private final IndexValueReader indexValueReader;

    DailyRateCalculator(IndexValueReader indexValueReader) {
        this.indexValueReader = indexValueReader;
    }

    @Override
    public BigDecimal indexFactor(UUID indexId, LocalDate monthCountStart, LocalDate start, LocalDate end, BigDecimal indexPercentage,
            IntermediateCut cut) {
        DayCounter.requireNotBefore(start, end);
        List<LocalDate> businessDays = start.datesUntil(end).filter(BusinessDayCounter.NATIONAL::isBusinessDay).toList();
        IndexValuesNeeded rates = new IndexValuesNeeded(indexValueReader, indexId, start, end, end);
        // The factor up to a business day needs the rates of the days before it, and not its own.
        Function<LocalDate, LocalDate> latestUsableDate = missing -> missing;

        BigDecimal indexFactor = cut.apply(BigDecimal.ONE);
        for (LocalDate businessDay : businessDays) {
            BigDecimal rate = rates.on(businessDay, latestUsableDate);
            // A variation is one value, cut once, after the 1 is subtracted.
            BigDecimal variation = cut.apply(compoundingFactor(rate, ONE_BUSINESS_DAY_IN_YEARS).subtract(BigDecimal.ONE));
            BigDecimal periodFactor = IndexValuesNeeded.periodFactor(variation, indexPercentage, businessDay, cut);

            // The product is cut after each period factor, and not only at its end.
            indexFactor = cut.apply(indexFactor.multiply(periodFactor, MathContext.DECIMAL128));
        }
        return indexFactor;
    }
}
