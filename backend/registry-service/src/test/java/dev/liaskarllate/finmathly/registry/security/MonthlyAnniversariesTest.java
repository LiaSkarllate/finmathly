package dev.liaskarllate.finmathly.registry.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class MonthlyAnniversariesTest {

    private final MonthlyAnniversaries ofJuly15 = new MonthlyAnniversaries(LocalDate.of(2000, 7, 15));
    private final MonthlyAnniversaries ofJanuary31 = new MonthlyAnniversaries(LocalDate.of(2026, 1, 31));

    @Test
    void theDateFromWhichTheMonthsAreCountedIsAnAnniversary() {
        assertThat(ofJuly15.include(LocalDate.of(2000, 7, 15))).isTrue();
    }

    @Test
    void anAnniversaryFallsOnTheSameDayOfALaterMonth() {
        assertThat(ofJuly15.include(LocalDate.of(2000, 8, 15))).isTrue();
        assertThat(ofJuly15.include(LocalDate.of(2031, 5, 15))).isTrue();
        assertThat(ofJuly15.include(LocalDate.of(2031, 5, 14))).isFalse();
        assertThat(ofJuly15.include(LocalDate.of(2031, 5, 16))).isFalse();
    }

    @Test
    void noAnniversaryFallsBeforeTheDateFromWhichTheMonthsAreCounted() {
        assertThat(ofJuly15.include(LocalDate.of(2000, 6, 15))).isFalse();
    }

    @Test
    void anAnniversaryFallsOnTheLastDayOfAMonthWithoutTheDay() {
        assertThat(ofJanuary31.include(LocalDate.of(2026, 2, 28))).isTrue();
        assertThat(ofJanuary31.include(LocalDate.of(2026, 4, 30))).isTrue();
        assertThat(ofJanuary31.include(LocalDate.of(2028, 2, 29))).isTrue();
    }

    @Test
    void anAnniversaryIsCountedFromTheStartDateAndNotFromThePreviousAnniversary() {
        assertThat(ofJanuary31.include(LocalDate.of(2026, 3, 31))).isTrue();
        assertThat(ofJanuary31.include(LocalDate.of(2026, 3, 28))).isFalse();
    }

    @Test
    void theSixthAnniversaryAfterAnotherFallsSixMonthsLater() {
        assertThat(ofJuly15.sixthAfter(LocalDate.of(2025, 11, 15))).isEqualTo(LocalDate.of(2026, 5, 15));
        assertThat(ofJanuary31.sixthAfter(LocalDate.of(2026, 2, 28))).isEqualTo(LocalDate.of(2026, 8, 31));
    }
}
