package dev.liaskarllate.finmathly.calculation.schedule;

import java.math.BigDecimal;

import dev.liaskarllate.finmathly.calculation.cut.IntermediateCut;

/**
 * What an event needs and the state of the payments does not hold, as it is
 * on the date of the event.
 *
 * @param compoundingFactor     from the start of the current interest period to the date
 * @param adjustmentFactor      from the adjustment start date to the date
 * @param keptInterestGrowth    by how much the kept interest was multiplied since the date on which the state keeps it
 * @param amortizationBaseValue the value to which an amortization fraction applies
 * @param cut                   cuts each value that the event calculates
 */
public record EventContext(BigDecimal compoundingFactor, BigDecimal adjustmentFactor, BigDecimal keptInterestGrowth,
        BigDecimal amortizationBaseValue, IntermediateCut cut) {
}
