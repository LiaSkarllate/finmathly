package dev.liaskarllate.finmathly.calculation.index;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import dev.liaskarllate.finmathly.calculation.cut.IntermediateCut;

public interface IndexFactorCalculator {

    /**
     * Returns the index factor from start to end, the product of the period
     * factors between them: start is included, end is not. The factor of no
     * period is 1. Rejects the dates when the index value type cannot handle
     * them, a value that is needed and not held, and a period factor that
     * is zero or negative.
     *
     * @param monthCountStart the date from which the months of a monthly index number are counted
     * @param indexPercentage the percentage of each variation that enters its period factor, as a decimal
     * @param cut             cuts each variation, each period factor and the index factor
     */
    BigDecimal indexFactor(UUID indexId, LocalDate monthCountStart, LocalDate start, LocalDate end, BigDecimal indexPercentage,
            IntermediateCut cut);
}
