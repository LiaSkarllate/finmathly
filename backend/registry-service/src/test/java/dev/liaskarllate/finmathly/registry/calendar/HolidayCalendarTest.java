package dev.liaskarllate.finmathly.registry.calendar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.registry.rule.BrokenRuleException;

class HolidayCalendarTest {

    private static final LocalDate TIRADENTES_2026 = LocalDate.of(2026, 4, 21);
    private static final LocalDate CHRISTMAS_2027 = LocalDate.of(2027, 12, 25);

    private final HolidayCalendar calendar = new HolidayCalendar(List.of(TIRADENTES_2026, CHRISTMAS_2027));

    @Test
    void tellsAHolidayFromAnotherDay() {
        assertThat(calendar.isHoliday(TIRADENTES_2026)).isTrue();
        assertThat(calendar.isHoliday(TIRADENTES_2026.plusDays(1))).isFalse();
    }

    @Test
    void coversEveryDayFromTheFirstYearToTheLastYearOfItsList() {
        assertThat(calendar.isHoliday(LocalDate.of(2026, 1, 1))).isFalse();
        assertThat(calendar.isHoliday(LocalDate.of(2027, 12, 31))).isFalse();
    }

    @Test
    void rejectsADateOutsideTheYearsItCoversAndNamesTheFirstAndTheLastCoveredDates() {
        assertThatThrownBy(() -> calendar.isHoliday(LocalDate.of(2028, 1, 1)))
                .isInstanceOfSatisfying(BrokenRuleException.class, broken -> {
                    assertThat(broken.getType()).isEqualTo("date-outside-holiday-calendar");
                    assertThat(broken.getFields()).containsEntry("date", LocalDate.of(2028, 1, 1))
                            .containsEntry("firstCoveredDate", LocalDate.of(2026, 1, 1))
                            .containsEntry("lastCoveredDate", LocalDate.of(2027, 12, 31));
                });
        assertThatThrownBy(() -> calendar.isHoliday(LocalDate.of(2025, 12, 31))).isInstanceOf(BrokenRuleException.class);
    }

    @Test
    void theNationalCalendarHoldsTheListOfAnbimaFrom2001To2099() {
        assertThat(HolidayCalendar.NATIONAL.isHoliday(LocalDate.of(2001, 1, 1))).isTrue();
        assertThat(HolidayCalendar.NATIONAL.isHoliday(LocalDate.of(2026, 6, 4))).isTrue();
        assertThat(HolidayCalendar.NATIONAL.isHoliday(LocalDate.of(2099, 12, 25))).isTrue();
        assertThat(HolidayCalendar.NATIONAL.isHoliday(LocalDate.of(2099, 12, 31))).isFalse();
        assertThatThrownBy(() -> HolidayCalendar.NATIONAL.isHoliday(LocalDate.of(2100, 1, 1)))
                .isInstanceOf(BrokenRuleException.class);
        assertThatThrownBy(() -> HolidayCalendar.NATIONAL.isHoliday(LocalDate.of(2000, 12, 31)))
                .isInstanceOf(BrokenRuleException.class);
    }
}
