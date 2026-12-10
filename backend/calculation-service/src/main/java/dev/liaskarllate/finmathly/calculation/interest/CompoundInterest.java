package dev.liaskarllate.finmathly.calculation.interest;

import java.math.BigDecimal;
import java.math.MathContext;

import ch.obermuhlner.math.big.BigDecimalMath;

public final class CompoundInterest {

    private CompoundInterest() {
    }

    /**
     * Returns the compounding factor of a rate over a term, (1 + rate) raised
     * to the term, at the working precision of every calculation.
     *
     * @param rate        an effective annual rate greater than -1, as a decimal
     * @param termInYears the term, zero or more
     */
    public static BigDecimal compoundingFactor(BigDecimal rate, BigDecimal termInYears) {
        return BigDecimalMath.pow(BigDecimal.ONE.add(rate), termInYears, MathContext.DECIMAL128);
    }
}
