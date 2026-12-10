package dev.liaskarllate.finmathly.calculation.daycount;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class DayCountConventionTest {

    private static final LocalDate SEMESTER_START = LocalDate.of(2026, 1, 1);
    private static final LocalDate SEMESTER_END = LocalDate.of(2026, 7, 1);

    @Test
    void businessDaysOver252DivideTheBusinessDaysBy252() {
        assertThat(DaysOverFixedBase.BUSINESS_252.daysBetween(LocalDate.of(2026, 1, 2), LocalDate.of(2026, 7, 7))).isEqualTo(126);
        assertThat(DaysOverFixedBase.BUSINESS_252.termInYears(LocalDate.of(2026, 1, 2), LocalDate.of(2026, 7, 7)))
                .isEqualByComparingTo("0.5");
    }

    @Test
    void calendarDaysOver365DivideTheCalendarDaysBy365() {
        assertThat(DaysOverFixedBase.ACTUAL_365.termInYears(LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 1)))
                .isEqualByComparingTo("1");
        assertThat(DaysOverFixedBase.ACTUAL_365.daysBetween(SEMESTER_START, SEMESTER_END)).isEqualTo(181);
    }

    @Test
    void calendarDaysOver360DivideTheCalendarDaysBy360() {
        assertThat(DaysOverFixedBase.ACTUAL_360.termInYears(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 27)))
                .isEqualByComparingTo("1");
        assertThat(DaysOverFixedBase.ACTUAL_360.termInYears(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 4, 1)))
                .isEqualByComparingTo("0.25");
    }

    @Test
    void aTermThatDoesNotEndIsKeptWith34SignificantDigits() {
        BigDecimal oneBusinessDay = DaysOverFixedBase.BUSINESS_252.termInYears(LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 5));

        assertThat(oneBusinessDay).isEqualTo(new BigDecimal("0.003968253968253968253968253968253968"));
        assertThat(oneBusinessDay.precision()).isEqualTo(34);
    }

    @Test
    void aFixedBaseIgnoresTheEndOfTheInterestPeriod() {
        assertThat(DaysOverFixedBase.BUSINESS_252.termInYears(LocalDate.of(2026, 1, 2), LocalDate.of(2026, 7, 7), LocalDate.of(2027, 1, 2)))
                .isEqualByComparingTo("0.5");
    }

    @Test
    void aWholeSemiannualPeriodIsHalfAYearWhateverItsBusinessDays() {
        assertThat(DaysOverFixedBase.BUSINESS_252.daysBetween(SEMESTER_START, SEMESTER_END)).isEqualTo(122);
        assertThat(DaysOverPeriodBase.BUSINESS_SEMIANNUAL.termInYears(SEMESTER_START, SEMESTER_END, SEMESTER_END))
                .isEqualByComparingTo("0.5");

        LocalDate nextSemesterEnd = LocalDate.of(2027, 1, 1);
        assertThat(DaysOverFixedBase.BUSINESS_252.daysBetween(SEMESTER_END, nextSemesterEnd)).isEqualTo(127);
        assertThat(DaysOverPeriodBase.BUSINESS_SEMIANNUAL.termInYears(SEMESTER_END, nextSemesterEnd, nextSemesterEnd))
                .isEqualByComparingTo("0.5");
    }

    @Test
    void theTermInsideASemiannualPeriodGrowsWithTheBusinessDaysElapsed() {
        LocalDate afterHalfTheBusinessDays = LocalDate.of(2026, 4, 1);

        assertThat(DaysOverFixedBase.BUSINESS_252.daysBetween(SEMESTER_START, afterHalfTheBusinessDays)).isEqualTo(61);
        assertThat(DaysOverPeriodBase.BUSINESS_SEMIANNUAL.termInYears(SEMESTER_START, afterHalfTheBusinessDays, SEMESTER_END))
                .isEqualByComparingTo("0.25");
    }

    @Test
    void aConventionSaysTheDaysItCountedUnderTheirTypeOfDay() {
        LocalDate nextSemesterEnd = LocalDate.of(2027, 1, 1);

        assertThat(DaysOverFixedBase.BUSINESS_252.daysCounted(LocalDate.of(2026, 1, 2), LocalDate.of(2026, 7, 7), nextSemesterEnd))
                .isEqualTo(new DaysCounted(126L, null, null));
        assertThat(DaysOverFixedBase.ACTUAL_365.daysCounted(SEMESTER_START, SEMESTER_END, nextSemesterEnd))
                .isEqualTo(new DaysCounted(null, 181L, null));
        assertThat(DaysOverFixedBase.ACTUAL_360.daysCounted(SEMESTER_START, SEMESTER_START, SEMESTER_END))
                .isEqualTo(new DaysCounted(null, 0L, null));
        assertThat(DaysOverPeriodBase.BUSINESS_SEMIANNUAL.daysCounted(SEMESTER_END, LocalDate.of(2026, 11, 30), nextSemesterEnd))
                .isEqualTo(new DaysCounted(104L, null, 127L));
    }

    @Test
    void aConventionIsFoundByTheNameThatASnapshotCarries() {
        assertThat(DayCountConvention.named("BUSINESS_252")).isSameAs(DaysOverFixedBase.BUSINESS_252);
        assertThat(DayCountConvention.named("ACTUAL_365")).isSameAs(DaysOverFixedBase.ACTUAL_365);
        assertThat(DayCountConvention.named("ACTUAL_360")).isSameAs(DaysOverFixedBase.ACTUAL_360);
        assertThat(DayCountConvention.named("BUSINESS_SEMIANNUAL")).isSameAs(DaysOverPeriodBase.BUSINESS_SEMIANNUAL);
        assertThat(DayCountConvention.named("BUSINESS_SEMIANNUAL").name()).isEqualTo("BUSINESS_SEMIANNUAL");
    }

    @Test
    void rejectsANameThatNoConventionHas() {
        assertThatThrownBy(() -> DayCountConvention.named("THIRTY_360")).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("THIRTY_360");
    }

    @Test
    void theTermAtTheStartOfASemiannualPeriodIsZero() {
        assertThat(DaysOverPeriodBase.BUSINESS_SEMIANNUAL.termInYears(SEMESTER_START, SEMESTER_START, SEMESTER_END))
                .isEqualByComparingTo("0");
        assertThat(DaysOverPeriodBase.BUSINESS_SEMIANNUAL.termInYears(SEMESTER_START, LocalDate.of(2026, 1, 2), SEMESTER_END))
                .isEqualByComparingTo("0");
    }
}
