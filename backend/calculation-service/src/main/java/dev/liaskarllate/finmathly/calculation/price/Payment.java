package dev.liaskarllate.finmathly.calculation.price;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;

import dev.liaskarllate.finmathly.calculation.cut.IntermediateCut;
import dev.liaskarllate.finmathly.calculation.daycount.DaysOverFixedBase;
import dev.liaskarllate.finmathly.calculation.interest.CompoundInterest;

/**
 * A payment of the payment schedule after the calculation date, with its
 * present value on that date.
 *
 * @param days         from the calculation date to the payment, by the day count convention of the market rate
 * @param payment      what one unit pays on the payment date
 * @param presentValue the payment discounted at the market rate, cut by the intermediate cut rule
 */
public record Payment(LocalDate paymentDate, long days, BigDecimal payment, BigDecimal presentValue) {

    /**
     * Returns the payment with its present value on the calculation date:
     * the payment divided by the compounding factor of the market rate over
     * the term in years from the calculation date to the payment date.
     * Rejects a compounding factor that the intermediate cut rule cuts to
     * zero, and a count of business days that needs a date outside the
     * holiday calendar.
     *
     * @param marketRate an effective annual rate greater than -1, as a decimal
     * @param convention the day count convention of the market rate
     */
    static Payment discounted(LocalDate paymentDate, BigDecimal payment, BigDecimal marketRate, DaysOverFixedBase convention,
            LocalDate calculationDate, IntermediateCut cut) {
        BigDecimal termInYears = cut.apply(convention.termInYears(calculationDate, paymentDate));
        BigDecimal compoundingFactor = cut.apply(CompoundInterest.compoundingFactor(marketRate, termInYears));
        BigDecimal presentValue = cut.apply(payment.divide(cut.requireNotCutToZero(compoundingFactor), MathContext.DECIMAL128));

        return new Payment(paymentDate, convention.daysBetween(calculationDate, paymentDate), payment, presentValue);
    }
}
