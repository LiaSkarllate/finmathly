package dev.liaskarllate.finmathly.calculation.schedule;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.Map;

import dev.liaskarllate.finmathly.calculation.cut.IntermediateCut;
import dev.liaskarllate.finmathly.calculation.rejection.NotCalculableException;
import dev.liaskarllate.finmathly.calculation.security.Event;

/**
 * The state of the payments of a security after an event.
 *
 * @param outstandingFaceValue  the outstanding face value (VNe) that the event leaves
 * @param keptInterestOnItsDate the interest that the amortizations of the current interest period kept, accrued and
 *                              not yet paid, as it was on keptInterestDate
 * @param interestPeriodStart   the start of the current interest period
 * @param keptInterestDate      the date of the last amortization that kept interest
 * @param payment               what the event paid
 */
public record PaymentScheduleState(BigDecimal outstandingFaceValue, BigDecimal keptInterestOnItsDate, LocalDate interestPeriodStart,
        LocalDate keptInterestDate, BigDecimal payment) {

    static PaymentScheduleState atCompoundingStart(BigDecimal outstandingFaceValue, LocalDate compoundingStartDate) {
        return new PaymentScheduleState(outstandingFaceValue, BigDecimal.ZERO, compoundingStartDate, compoundingStartDate, BigDecimal.ZERO);
    }

    /**
     * Returns the state after the event. Rejects an amortization that would
     * leave the outstanding face value zero or negative, or the debt
     * negative, and a capitalization that would divide by an adjustment
     * factor cut to zero.
     */
    PaymentScheduleState apply(Event event, EventContext context) {
        return switch (event.eventType()) {
            case INTEREST_PAYMENT -> payAccruedInterest(event.eventDate(), context);
            case AMORTIZATION -> amortize(event, context);
            case INTEREST_CAPITALIZATION -> capitalizeAccruedInterest(event.eventDate(), context);
        };
    }

    /** Returns the adjusted face value (VNA) on the date of the context. */
    public BigDecimal adjustedFaceValue(EventContext context) {
        return context.cut().apply(outstandingFaceValue.multiply(context.adjustmentFactor(), MathContext.DECIMAL128));
    }

    /** Returns the kept interest on the date of the context, 0 when no amortization kept any. */
    public BigDecimal keptInterest(EventContext context) {
        return context.cut().apply(keptInterestOnItsDate.multiply(context.keptInterestGrowth(), MathContext.DECIMAL128));
    }

    // An interest event settles all the interest accrued, the kept interest
    // included, and starts a new interest period.
    private PaymentScheduleState payAccruedInterest(LocalDate eventDate, EventContext context) {
        return new PaymentScheduleState(outstandingFaceValue, BigDecimal.ZERO, eventDate, eventDate, interest(context));
    }

    private PaymentScheduleState capitalizeAccruedInterest(LocalDate eventDate, EventContext context) {
        IntermediateCut cut = context.cut();
        // The outstanding face value is kept without monetary adjustment, so the interest enters it without its own.
        BigDecimal capitalizedInterest = interest(context).divide(cut.requireNotCutToZero(context.adjustmentFactor()), MathContext.DECIMAL128);

        return new PaymentScheduleState(cut.apply(outstandingFaceValue.add(capitalizedInterest, MathContext.DECIMAL128)), BigDecimal.ZERO,
                eventDate, eventDate, cut.apply(BigDecimal.ZERO));
    }

    private PaymentScheduleState amortize(Event amortization, EventContext context) {
        IntermediateCut cut = context.cut();
        BigDecimal amortizedFaceValue = cut.apply(amortization.amortizationFraction().multiply(context.amortizationBaseValue(), MathContext.DECIMAL128));
        BigDecimal adjustedAmortizedFaceValue = cut.apply(amortizedFaceValue.multiply(context.adjustmentFactor(), MathContext.DECIMAL128));
        // The amortization repays the amortized part without its interest, which is kept until the next interest event.
        BigDecimal interestOfTheAmortizedPart = cut.apply(adjustedAmortizedFaceValue.multiply(context.compoundingFactor().subtract(BigDecimal.ONE), MathContext.DECIMAL128));
        BigDecimal keptInterest = keptInterest(context).add(interestOfTheAmortizedPart, MathContext.DECIMAL128);

        PaymentScheduleState amortized = new PaymentScheduleState(cut.apply(outstandingFaceValue.subtract(amortizedFaceValue, MathContext.DECIMAL128)),
                keptInterest, interestPeriodStart, amortization.eventDate(), adjustedAmortizedFaceValue);
        amortized.requireAFaceValueToRepayAndNoNegativeDebt(amortization.eventDate(), context);
        return amortized;
    }

    private BigDecimal interest(EventContext context) {
        BigDecimal interestOfThePeriod = adjustedFaceValue(context).multiply(context.compoundingFactor().subtract(BigDecimal.ONE), MathContext.DECIMAL128);
        return context.cut().apply(interestOfThePeriod.add(keptInterest(context), MathContext.DECIMAL128));
    }

    private void requireAFaceValueToRepayAndNoNegativeDebt(LocalDate amortizationDate, EventContext context) {
        if (outstandingFaceValue.signum() <= 0) {
            throw new NotCalculableException("outstanding-face-value-not-positive",
                    "The amortization of " + amortizationDate + " would leave the outstanding face value (VNe) at " + outstandingFaceValue.toPlainString()
                            + ", and only the final amortization repays all that remains. Please correct the event schedule of the security.",
                    Map.of("eventDate", amortizationDate));
        }
        // The debt is the adjusted face value with the interest accrued and not yet paid, the kept interest included.
        BigDecimal debt = adjustedFaceValue(context).multiply(context.compoundingFactor(), MathContext.DECIMAL128).add(keptInterestOnItsDate, MathContext.DECIMAL128);
        if (debt.signum() < 0) {
            throw new NotCalculableException("debt-negative",
                    "The amortization of " + amortizationDate + " would leave the debt of the security negative, at " + debt.toPlainString()
                            + ". Please correct the event schedule or the contractual rate of the security.",
                    Map.of("eventDate", amortizationDate));
        }
    }
}
