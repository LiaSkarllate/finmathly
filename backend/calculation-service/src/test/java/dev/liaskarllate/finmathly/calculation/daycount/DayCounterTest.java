package dev.liaskarllate.finmathly.calculation.daycount;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.calculation.rejection.NotCalculableException;

class DayCounterTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 4, 20);
    private static final LocalDate TIRADENTES = LocalDate.of(2026, 4, 21);
    private static final LocalDate NEXT_MONDAY = LocalDate.of(2026, 4, 27);

    private final BusinessDayCounter businessDays = new BusinessDayCounter(new HolidayCalendar(List.of(TIRADENTES)));

    @Test
    void calendarDaysCountEveryDayFromTheStartToTheDayBeforeTheEnd() {
        assertThat(CalendarDayCounter.INSTANCE.daysBetween(MONDAY, NEXT_MONDAY)).isEqualTo(7);
        assertThat(CalendarDayCounter.INSTANCE.daysBetween(MONDAY, MONDAY.plusDays(1))).isEqualTo(1);
        assertThat(CalendarDayCounter.INSTANCE.daysBetween(MONDAY, MONDAY)).isZero();
    }

    @Test
    void businessDaysLeaveOutWeekendsAndHolidays() {
        assertThat(businessDays.daysBetween(MONDAY, NEXT_MONDAY)).isEqualTo(4);
    }

    @Test
    void businessDaysCountTheStartAndNotTheEnd() {
        assertThat(businessDays.daysBetween(MONDAY, TIRADENTES)).isEqualTo(1);
        assertThat(businessDays.daysBetween(TIRADENTES, TIRADENTES.plusDays(1))).isZero();
        assertThat(businessDays.daysBetween(MONDAY, MONDAY)).isZero();
    }

    @Test
    void aWeekendOrAHolidayIsNotABusinessDay() {
        assertThat(businessDays.isBusinessDay(MONDAY)).isTrue();
        assertThat(businessDays.isBusinessDay(TIRADENTES)).isFalse();
        assertThat(businessDays.isBusinessDay(LocalDate.of(2026, 4, 25))).isFalse();
        assertThat(businessDays.isBusinessDay(LocalDate.of(2026, 4, 26))).isFalse();
    }

    @Test
    void rejectsAnEndBeforeTheStart() {
        assertThatThrownBy(() -> CalendarDayCounter.INSTANCE.daysBetween(NEXT_MONDAY, MONDAY))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> businessDays.daysBetween(NEXT_MONDAY, MONDAY)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void theNationalCounterCountsUpToTheLastDayOfTheHolidayCalendar() {
        assertThat(BusinessDayCounter.NATIONAL.daysBetween(LocalDate.of(2099, 12, 28), LocalDate.of(2100, 1, 1))).isEqualTo(4);
    }

    @Test
    void rejectsACountThatNeedsADateOutsideTheHolidayCalendarAndNamesTheFirstSuchDate() {
        assertThatThrownBy(() -> BusinessDayCounter.NATIONAL.daysBetween(LocalDate.of(2099, 12, 28), LocalDate.of(2100, 1, 5)))
                .isInstanceOfSatisfying(NotCalculableException.class, rejection -> {
                    assertThat(rejection.getType()).isEqualTo("date-outside-holiday-calendar");
                    assertThat(rejection.getFields()).containsEntry("date", LocalDate.of(2100, 1, 1))
                            .containsEntry("firstCoveredDate", LocalDate.of(2001, 1, 1))
                            .containsEntry("lastCoveredDate", LocalDate.of(2099, 12, 31));
                });
        assertThatThrownBy(() -> BusinessDayCounter.NATIONAL.daysBetween(LocalDate.of(2000, 12, 29), LocalDate.of(2001, 1, 5)))
                .isInstanceOfSatisfying(NotCalculableException.class,
                        rejection -> assertThat(rejection.getFields()).containsEntry("date", LocalDate.of(2000, 12, 29)));
    }
}
