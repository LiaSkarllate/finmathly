package dev.liaskarllate.finmathly.registry.security;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

final class MonthlyAnniversaries {

    private final LocalDate monthCountStartDate;

    MonthlyAnniversaries(LocalDate monthCountStartDate) {
        this.monthCountStartDate = monthCountStartDate;
    }

    /**
     * Says whether the date falls a whole number of months after the date from
     * which the months are counted, that date included. A month ends on the
     * same day of the month as that date, or on the last day of the month when
     * that day does not exist.
     */
    boolean include(LocalDate date) {
        return !date.isBefore(monthCountStartDate) && after(monthsUntil(date)).equals(date);
    }

    LocalDate sixthAfter(LocalDate anniversary) {
        return after(monthsUntil(anniversary) + 6);
    }

    private long monthsUntil(LocalDate date) {
        return ChronoUnit.MONTHS.between(YearMonth.from(monthCountStartDate), YearMonth.from(date));
    }

    // Always counted from the start date, never from the previous
    // anniversary: after 31 January comes 28 February, and then 31 March.
    private LocalDate after(long months) {
        return monthCountStartDate.plusMonths(months);
    }
}
