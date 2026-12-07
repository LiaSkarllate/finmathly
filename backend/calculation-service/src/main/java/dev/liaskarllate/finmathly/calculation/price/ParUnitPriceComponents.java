package dev.liaskarllate.finmathly.calculation.price;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;

import org.springframework.lang.Nullable;

import dev.liaskarllate.finmathly.calculation.daycount.DaysCounted;
import dev.liaskarllate.finmathly.calculation.schedule.EventContext;
import dev.liaskarllate.finmathly.calculation.schedule.PaymentSchedule;
import dev.liaskarllate.finmathly.calculation.schedule.PaymentScheduleState;
import dev.liaskarllate.finmathly.calculation.schedule.SecurityFactors;
import dev.liaskarllate.finmathly.calculation.security.IndexFactorApplication;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshot;

/**
 * The values from which the par unit price (PU par) of a security on a date
 * is built, each cut by the intermediate cut rule. A component that the
 * security does not have is null: the adjustment factor without monetary
 * adjustment, the days, the term in years and the rate factor without a
 * contractual rate, the index factor unless it multiplies the rate factor,
 * and the start of the interest period without a source of interest.
 *
 * @param termInYears       from the start of the current interest period to the date, by the day count convention
 *                          of the contractual rate, which also counted the days
 * @param compoundingFactor from the start of the current interest period to the date
 * @param keptInterest      0 when no amortization of the current interest period kept any
 */
public record ParUnitPriceComponents(
        BigDecimal outstandingFaceValue,
        @Nullable BigDecimal indexPercentage,
        @Nullable LocalDate adjustmentStartDate,
        @Nullable BigDecimal adjustmentFactor,
        BigDecimal adjustedFaceValue,
        @Nullable LocalDate interestPeriodStartDate,
        @Nullable Long businessDaysSincePeriodStart,
        @Nullable Long calendarDaysSincePeriodStart,
        @Nullable Long businessDaysInPeriod,
        @Nullable BigDecimal termInYears,
        @Nullable BigDecimal contractualRate,
        @Nullable BigDecimal rateFactor,
        @Nullable BigDecimal indexFactor,
        BigDecimal compoundingFactor,
        BigDecimal keptInterest) {

    private static final DaysCounted NO_DAYS = new DaysCounted(null, null, null);

    /**
     * Returns the components of the par unit price (PU par) of the security
     * on the date, after the events of that date. Rejects what an event or a
     * factor rejects, such as a date that needs an index value not held.
     */
    public static ParUnitPriceComponents on(LocalDate calculationDate, SecuritySnapshot snapshot, SecurityFactors factors,
            PaymentSchedule schedule) {
        PaymentScheduleState state = schedule.stateOn(calculationDate);
        EventContext context = schedule.contextOn(calculationDate, state);
        LocalDate periodStart = state.interestPeriodStart();
        LocalDate periodEnd = schedule.interestPeriodEnd(periodStart);
        boolean hasContractualRate = snapshot.hasContractualRate();
        DaysCounted days = hasContractualRate
                ? snapshot.contractualRateDayCountConvention().daysCounted(periodStart, calculationDate, periodEnd)
                : NO_DAYS;

        return new ParUnitPriceComponents(
                state.outstandingFaceValue(),
                snapshot.indexPercentage(),
                snapshot.adjustmentStartDate(),
                snapshot.indexFactorApplication() == IndexFactorApplication.OUTSTANDING_FACE_VALUE ? context.adjustmentFactor() : null,
                state.adjustedFaceValue(context),
                snapshot.hasSourceOfInterest() ? periodStart : null,
                days.businessDays(),
                days.calendarDays(),
                days.businessDaysInPeriod(),
                hasContractualRate ? factors.termInYears(periodStart, calculationDate, periodEnd) : null,
                snapshot.contractualRate(),
                hasContractualRate ? factors.rateFactor(periodStart, calculationDate, periodEnd) : null,
                snapshot.indexFactorApplication() == IndexFactorApplication.RATE_FACTOR ? factors.indexFactor(periodStart, calculationDate) : null,
                context.compoundingFactor(),
                state.keptInterest(context));
    }

    /**
     * Returns the par unit price (PU par) of one unit that the components
     * give, cut by the output cut rule of the security.
     */
    public BigDecimal parUnitPrice(SecuritySnapshot snapshot) {
        BigDecimal accruedValue = snapshot.intermediateCut().apply(adjustedFaceValue.multiply(compoundingFactor, MathContext.DECIMAL128));
        return snapshot.cutByOutputRule(accruedValue.add(keptInterest, MathContext.DECIMAL128));
    }
}
