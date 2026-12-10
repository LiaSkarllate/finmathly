package dev.liaskarllate.finmathly.registry.calendar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.registry.rule.BrokenRuleException;

class BusinessDaysTest {

    private static final LocalDate TIRADENTES_2026 = LocalDate.of(2026, 4, 21);

    private final BusinessDays businessDays = new BusinessDays(new HolidayCalendar(List.of(TIRADENTES_2026)));

    @Test
    void aWeekdayThatIsNotAHolidayIsABusinessDay() {
        assertThat(businessDays.include(LocalDate.of(2026, 4, 20))).isTrue();
    }

    @Test
    void aSaturdayAndASundayAreNotBusinessDays() {
        assertThat(businessDays.include(LocalDate.of(2026, 4, 18))).isFalse();
        assertThat(businessDays.include(LocalDate.of(2026, 4, 19))).isFalse();
    }

    @Test
    void aHolidayOnAWeekdayIsNotABusinessDay() {
        assertThat(businessDays.include(TIRADENTES_2026)).isFalse();
    }

    @Test
    void rejectsADateOutsideTheYearsOfTheHolidayCalendarEvenOnAWeekend() {
        assertThatThrownBy(() -> businessDays.include(LocalDate.of(2027, 1, 2)))
                .isInstanceOfSatisfying(BrokenRuleException.class,
                        broken -> assertThat(broken.getType()).isEqualTo("date-outside-holiday-calendar"));
    }
}
