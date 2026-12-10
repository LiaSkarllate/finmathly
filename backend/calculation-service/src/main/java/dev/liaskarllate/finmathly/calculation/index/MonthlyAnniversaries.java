package dev.liaskarllate.finmathly.calculation.index;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

import dev.liaskarllate.finmathly.calculation.rejection.NotCalculableException;

/**
 * The monthly anniversaries of the date from which the months of a monthly
 * index number are counted. An anniversary falls on the same day of the
 * month as that date, or on the last day of the month when that day does not
 * exist, and that date is the first of them.
 */
public final class MonthlyAnniversaries {

    private final LocalDate monthCountStartDate;

    public MonthlyAnniversaries(LocalDate monthCountStartDate) {
        this.monthCountStartDate = monthCountStartDate;
    }

    public boolean include(LocalDate date) {
        return !date.isBefore(monthCountStartDate) && inMonthOf(date).equals(date);
    }

    /**
     * Rejects a date that is not a monthly anniversary, because finmathly
     * does not prorate a partial month. The rejection names the anniversaries
     * next to the date, with no previous one for a date before the first.
     */
    public void requireToInclude(LocalDate date) {
        if (!include(date)) {
            Map<String, Object> fields = new HashMap<>();
            fields.put("date", date);
            fields.put("monthCountStartDate", monthCountStartDate);
            fields.put("previousAnniversary", date.isAfter(monthCountStartDate) ? latestBefore(date) : null);
            fields.put("nextAnniversary", date.isBefore(monthCountStartDate) ? monthCountStartDate : firstAfter(date));
            throw new NotCalculableException("calculation-date-not-monthly-anniversary",
                    date + " is not a monthly anniversary of " + monthCountStartDate + ", the date from which the months of the index"
                            + " are counted, and the index has one value a month. Please use a date on a monthly anniversary.",
                    fields);
        }
    }

    /** Returns the latest anniversary before a date that is after the first anniversary. */
    public LocalDate latestBefore(LocalDate date) {
        LocalDate inItsMonth = inMonthOf(date);
        return inItsMonth.isBefore(date) ? inItsMonth : inMonthOf(date.minusMonths(1));
    }

    public LocalDate firstAfter(LocalDate date) {
        LocalDate inItsMonth = inMonthOf(date);
        return inItsMonth.isAfter(date) ? inItsMonth : inMonthOf(date.plusMonths(1));
    }

    /**
     * Returns the anniversary that falls in the month of the date, which
     * comes before the first anniversary when that month does.
     */
    public LocalDate inMonthOf(LocalDate date) {
        // Always counted from the start date, never from the previous
        // anniversary: after 31 January comes 28 February, and then 31 March.
        return monthCountStartDate.plusMonths(ChronoUnit.MONTHS.between(YearMonth.from(monthCountStartDate), YearMonth.from(date)));
    }
}
