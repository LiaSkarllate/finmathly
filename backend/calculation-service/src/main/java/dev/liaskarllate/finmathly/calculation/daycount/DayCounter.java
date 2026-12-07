package dev.liaskarllate.finmathly.calculation.daycount;

import java.time.LocalDate;

public interface DayCounter {

    /**
     * Counts the days from start to end: start is counted, end is not.
     * Rejects an end before the start, and a day it cannot classify, such as
     * one outside the years of a holiday calendar.
     */
    long daysBetween(LocalDate start, LocalDate end);

    /** Returns the same count, under the type of day that this counter counts. */
    DaysCounted count(LocalDate start, LocalDate end);

    static void requireNotBefore(LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("The end of a count of days, " + end + ", is before its start, " + start + ".");
        }
    }
}
