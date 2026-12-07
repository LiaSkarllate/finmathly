package dev.liaskarllate.finmathly.calculation.daycount;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class CalendarDayCounter implements DayCounter {

    public static final CalendarDayCounter INSTANCE = new CalendarDayCounter();

    private CalendarDayCounter() {
    }

    @Override
    public long daysBetween(LocalDate start, LocalDate end) {
        DayCounter.requireNotBefore(start, end);

        return ChronoUnit.DAYS.between(start, end);
    }

    @Override
    public DaysCounted count(LocalDate start, LocalDate end) {
        return DaysCounted.ofCalendarDays(daysBetween(start, end));
    }
}
