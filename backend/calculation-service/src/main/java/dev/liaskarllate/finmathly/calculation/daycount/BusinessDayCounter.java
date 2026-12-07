package dev.liaskarllate.finmathly.calculation.daycount;

import java.time.DayOfWeek;
import java.time.LocalDate;

public final class BusinessDayCounter implements DayCounter {

    public static final BusinessDayCounter NATIONAL = new BusinessDayCounter(HolidayCalendar.NATIONAL);

    private final HolidayCalendar calendar;

    BusinessDayCounter(HolidayCalendar calendar) {
        this.calendar = calendar;
    }

    @Override
    public long daysBetween(LocalDate start, LocalDate end) {
        DayCounter.requireNotBefore(start, end);

        return start.datesUntil(end).filter(this::isBusinessDay).count();
    }

    @Override
    public DaysCounted count(LocalDate start, LocalDate end) {
        return DaysCounted.ofBusinessDays(daysBetween(start, end));
    }

    /**
     * Says whether the date is a business day. Rejects a weekday outside the
     * years of the holiday calendar, where it cannot tell.
     */
    public boolean isBusinessDay(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY && !calendar.isHoliday(date);
    }
}
