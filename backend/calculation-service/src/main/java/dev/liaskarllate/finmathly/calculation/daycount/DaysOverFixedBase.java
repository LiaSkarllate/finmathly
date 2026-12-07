package dev.liaskarllate.finmathly.calculation.daycount;

import java.math.BigDecimal;
import java.time.LocalDate;

public enum DaysOverFixedBase implements DayCountConvention {
    BUSINESS_252(BusinessDayCounter.NATIONAL, 252),
    ACTUAL_365(CalendarDayCounter.INSTANCE, 365),
    ACTUAL_360(CalendarDayCounter.INSTANCE, 360);

    private final DayCounter counter;
    private final int base;

    DaysOverFixedBase(DayCounter counter, int base) {
        this.counter = counter;
        this.base = base;
    }

    /** Counts the days of the convention from start to end: start is counted, end is not. */
    public long daysBetween(LocalDate start, LocalDate end) {
        return counter.daysBetween(start, end);
    }

    /** Returns the term in years between any two dates: start is counted, end is not. */
    public BigDecimal termInYears(LocalDate start, LocalDate end) {
        return DayCountConvention.divide(daysBetween(start, end), base);
    }

    @Override
    public BigDecimal termInYears(LocalDate periodStart, LocalDate end, LocalDate periodEnd) {
        return termInYears(periodStart, end);
    }

    @Override
    public DaysCounted daysCounted(LocalDate periodStart, LocalDate end, LocalDate periodEnd) {
        return counter.count(periodStart, end);
    }
}
