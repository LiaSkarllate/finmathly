package dev.liaskarllate.finmathly.calculation.daycount;

import org.springframework.lang.Nullable;

/**
 * The days that a day count convention counted to give a term in years, each
 * count under its type of day. A count that the convention does not make is
 * null.
 *
 * @param businessDaysInPeriod the business days of the whole interest period, from which a period base comes
 */
public record DaysCounted(@Nullable Long businessDays, @Nullable Long calendarDays, @Nullable Long businessDaysInPeriod) {

    static DaysCounted ofBusinessDays(long businessDays) {
        return new DaysCounted(businessDays, null, null);
    }

    static DaysCounted ofCalendarDays(long calendarDays) {
        return new DaysCounted(null, calendarDays, null);
    }

    DaysCounted withBusinessDaysInPeriod(long businessDaysInPeriod) {
        return new DaysCounted(businessDays, calendarDays, businessDaysInPeriod);
    }
}
