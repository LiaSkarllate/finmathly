package dev.liaskarllate.finmathly.registry.calendar;

import java.time.DayOfWeek;
import java.time.LocalDate;

public final class BusinessDays {

    public static final BusinessDays NATIONAL = new BusinessDays(HolidayCalendar.NATIONAL);

    private final HolidayCalendar calendar;

    BusinessDays(HolidayCalendar calendar) {
        this.calendar = calendar;
    }

    /**
     * Says whether the date is a business day. Rejects a date outside the
     * years of the holiday calendar.
     */
    public boolean include(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return !calendar.isHoliday(date) && day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY;
    }
}
