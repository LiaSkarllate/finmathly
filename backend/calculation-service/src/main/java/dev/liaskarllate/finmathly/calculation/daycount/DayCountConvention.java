package dev.liaskarllate.finmathly.calculation.daycount;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;

public interface DayCountConvention {

    /**
     * Returns the term in years from the start of an interest period to a
     * date inside it: the start is counted, the date is not.
     *
     * @param periodEnd the end of that interest period, from which a convention with a period base takes its base
     */
    BigDecimal termInYears(LocalDate periodStart, LocalDate end, LocalDate periodEnd);

    /** Returns the days that the convention counts to give that term in years. */
    DaysCounted daysCounted(LocalDate periodStart, LocalDate end, LocalDate periodEnd);

    /** Divides at the working precision of every calculation: 34 significant digits. */
    static BigDecimal divide(long days, long base) {
        return BigDecimal.valueOf(days).divide(BigDecimal.valueOf(base), MathContext.DECIMAL128);
    }
}
