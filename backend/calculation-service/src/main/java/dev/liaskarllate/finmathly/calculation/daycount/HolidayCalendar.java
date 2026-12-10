package dev.liaskarllate.finmathly.calculation.daycount;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import dev.liaskarllate.finmathly.calculation.rejection.NotCalculableException;

public final class HolidayCalendar {

    public static final HolidayCalendar NATIONAL = readFrom("/national-holidays.txt");

    private final Set<LocalDate> holidays;
    private final LocalDate firstCoveredDate;
    private final LocalDate lastCoveredDate;

    /** Covers every year from the one of its first holiday to the one of its last. */
    HolidayCalendar(Collection<LocalDate> holidays) {
        this.holidays = Set.copyOf(holidays);
        this.firstCoveredDate = Collections.min(holidays).withDayOfYear(1);
        this.lastCoveredDate = Collections.max(holidays).withMonth(12).withDayOfMonth(31);
    }

    private static HolidayCalendar readFrom(String resource) {
        try (InputStream file = HolidayCalendar.class.getResourceAsStream(resource);
                BufferedReader lines = new BufferedReader(new InputStreamReader(file, StandardCharsets.UTF_8))) {
            return new HolidayCalendar(lines.lines().map(LocalDate::parse).collect(Collectors.toSet()));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Says whether the date is a holiday. Rejects a date outside the years
     * that the calendar covers, where it cannot tell.
     */
    public boolean isHoliday(LocalDate date) {
        if (date.isBefore(firstCoveredDate) || date.isAfter(lastCoveredDate)) {
            throw new NotCalculableException("date-outside-holiday-calendar",
                    date + " is outside the years of the holiday calendar, so the business days up to it cannot be"
                            + " counted. Please use dates from " + firstCoveredDate + " to " + lastCoveredDate + ".",
                    Map.of("date", date, "firstCoveredDate", firstCoveredDate, "lastCoveredDate", lastCoveredDate));
        }

        return holidays.contains(date);
    }
}
