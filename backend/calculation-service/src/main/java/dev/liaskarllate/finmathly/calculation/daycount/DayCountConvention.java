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

    /** Returns the name of the convention, as a snapshot carries it. */
    String name();

    /** Returns the convention of a name, of either type. Rejects a name that no convention has. */
    static DayCountConvention named(String name) {
        for (DaysOverPeriodBase convention : DaysOverPeriodBase.values()) {
            if (convention.name().equals(name)) {
                return convention;
            }
        }
        return DaysOverFixedBase.valueOf(name);
    }

    /** Divides at the working precision of every calculation: 34 significant digits. */
    static BigDecimal divide(long days, long base) {
        return BigDecimal.valueOf(days).divide(BigDecimal.valueOf(base), MathContext.DECIMAL128);
    }
}
