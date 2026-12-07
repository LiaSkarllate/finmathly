package dev.liaskarllate.finmathly.calculation.index;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.UUID;
import java.util.function.Function;

import org.springframework.stereotype.Component;

import dev.liaskarllate.finmathly.calculation.cut.IntermediateCut;
import dev.liaskarllate.finmathly.calculation.daycount.DayCounter;

@Component
class MonthlyIndexNumberCalculator implements IndexFactorCalculator {

    private final IndexValueReader indexValueReader;

    MonthlyIndexNumberCalculator(IndexValueReader indexValueReader) {
        this.indexValueReader = indexValueReader;
    }

    @Override
    public BigDecimal indexFactor(UUID indexId, LocalDate monthCountStart, LocalDate start, LocalDate end, BigDecimal indexPercentage,
            IntermediateCut cut) {
        DayCounter.requireNotBefore(start, end);
        MonthlyAnniversaries anniversaries = new MonthlyAnniversaries(monthCountStart);
        anniversaries.requireToInclude(start);
        anniversaries.requireToInclude(end);

        LocalDate firstReferenceDate = referenceDateUsedOn(start);
        LocalDate lastReferenceDate = referenceDateUsedOn(end);
        IndexValuesNeeded values = new IndexValuesNeeded(indexValueReader, indexId, firstReferenceDate, lastReferenceDate.plusDays(1), end);
        Function<LocalDate, LocalDate> latestUsableDate = missing -> latestAnniversaryThatDoesNotUse(missing, anniversaries);

        BigDecimal indexFactor = cut.apply(BigDecimal.ONE);
        for (LocalDate previous = firstReferenceDate; previous.isBefore(lastReferenceDate); previous = previous.plusMonths(1)) {
            LocalDate referenceDate = previous.plusMonths(1);
            BigDecimal previousValue = values.on(previous, latestUsableDate);
            BigDecimal value = values.on(referenceDate, latestUsableDate);
            // A variation is one value, cut once, after the 1 is subtracted.
            BigDecimal variation = cut.apply(value.divide(previousValue, MathContext.DECIMAL128).subtract(BigDecimal.ONE));
            BigDecimal periodFactor = IndexValuesNeeded.periodFactor(variation, indexPercentage, referenceDate, cut);

            // The product is cut after each period factor, and not only at its end.
            indexFactor = cut.apply(indexFactor.multiply(periodFactor, MathContext.DECIMAL128));
        }
        return indexFactor;
    }

    // Each date uses the index value of the month before its own, the lag that the Treasury uses for the NTN-B.
    private static LocalDate referenceDateUsedOn(LocalDate date) {
        return date.withDayOfMonth(1).minusMonths(1);
    }

    // The anniversary in the month of a missing value uses the value of the month before it.
    private static LocalDate latestAnniversaryThatDoesNotUse(LocalDate missingReferenceDate, MonthlyAnniversaries anniversaries) {
        LocalDate anniversary = anniversaries.inMonthOf(missingReferenceDate);
        return anniversaries.include(anniversary) ? anniversary : null;
    }
}
