package dev.liaskarllate.finmathly.calculation.daycount;

import java.math.BigDecimal;
import java.time.LocalDate;

public enum DaysOverPeriodBase implements DayCountConvention {
    BUSINESS_SEMIANNUAL(BusinessDayCounter.NATIONAL, 2);

    private final DayCounter counter;
    private final int periodsPerYear;

    DaysOverPeriodBase(DayCounter counter, int periodsPerYear) {
        this.counter = counter;
        this.periodsPerYear = periodsPerYear;
    }

    @Override
    public BigDecimal termInYears(LocalDate periodStart, LocalDate end, LocalDate periodEnd) {
        long days = counter.daysBetween(periodStart, end);
        if (days == 0) {
            return BigDecimal.ZERO;
        }
        long base = counter.daysBetween(periodStart, periodEnd) * periodsPerYear;
        return DayCountConvention.divide(days, base);
    }

    @Override
    public DaysCounted daysCounted(LocalDate periodStart, LocalDate end, LocalDate periodEnd) {
        return counter.count(periodStart, end).withBusinessDaysInPeriod(counter.daysBetween(periodStart, periodEnd));
    }
}
