package dev.liaskarllate.finmathly.calculation.index;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.calculation.rejection.NotCalculableException;

class MonthlyAnniversariesTest {

    private final MonthlyAnniversaries ofThe15th = new MonthlyAnniversaries(LocalDate.of(2000, 7, 15));
    private final MonthlyAnniversaries ofThe31st = new MonthlyAnniversaries(LocalDate.of(2026, 1, 31));

    @Test
    void anAnniversaryFallsOnTheSameDayOfTheMonthAsTheStart() {
        assertThat(ofThe15th.include(LocalDate.of(2000, 7, 15))).isTrue();
        assertThat(ofThe15th.include(LocalDate.of(2026, 5, 15))).isTrue();
        assertThat(ofThe15th.include(LocalDate.of(2026, 5, 14))).isFalse();
        assertThat(ofThe15th.include(LocalDate.of(2000, 6, 15))).isFalse();
    }

    @Test
    void anAnniversaryFallsOnTheLastDayOfAMonthWithoutTheDayOfTheStart() {
        assertThat(ofThe31st.include(LocalDate.of(2026, 2, 28))).isTrue();
        assertThat(ofThe31st.include(LocalDate.of(2026, 3, 31))).isTrue();
        assertThat(ofThe31st.include(LocalDate.of(2026, 3, 28))).isFalse();
        assertThat(ofThe31st.include(LocalDate.of(2026, 4, 30))).isTrue();
    }

    @Test
    void findsTheAnniversaryInTheMonthOfADate() {
        assertThat(ofThe15th.inMonthOf(LocalDate.of(2026, 9, 1))).isEqualTo(LocalDate.of(2026, 9, 15));
        assertThat(ofThe31st.inMonthOf(LocalDate.of(2026, 2, 10))).isEqualTo(LocalDate.of(2026, 2, 28));
    }

    @Test
    void findsTheAnniversariesNextToADate() {
        assertThat(ofThe15th.latestBefore(LocalDate.of(2026, 3, 20))).isEqualTo(LocalDate.of(2026, 3, 15));
        assertThat(ofThe15th.firstAfter(LocalDate.of(2026, 3, 20))).isEqualTo(LocalDate.of(2026, 4, 15));
        assertThat(ofThe15th.latestBefore(LocalDate.of(2026, 3, 10))).isEqualTo(LocalDate.of(2026, 2, 15));
        assertThat(ofThe15th.firstAfter(LocalDate.of(2026, 3, 10))).isEqualTo(LocalDate.of(2026, 3, 15));
        assertThat(ofThe15th.latestBefore(LocalDate.of(2026, 3, 15))).isEqualTo(LocalDate.of(2026, 2, 15));
        assertThat(ofThe15th.firstAfter(LocalDate.of(2026, 3, 15))).isEqualTo(LocalDate.of(2026, 4, 15));
        assertThat(ofThe31st.latestBefore(LocalDate.of(2026, 3, 30))).isEqualTo(LocalDate.of(2026, 2, 28));
        assertThat(ofThe31st.firstAfter(LocalDate.of(2026, 2, 28))).isEqualTo(LocalDate.of(2026, 3, 31));
    }

    @Test
    void rejectsADateThatIsNotAMonthlyAnniversaryAndNamesTheAnniversariesNextToIt() {
        assertThatThrownBy(() -> ofThe15th.requireToInclude(LocalDate.of(2026, 5, 18)))
                .isInstanceOfSatisfying(NotCalculableException.class, rejection -> {
                    assertThat(rejection.getType()).isEqualTo("calculation-date-not-monthly-anniversary");
                    assertThat(rejection.getFields()).containsOnly(entry("date", LocalDate.of(2026, 5, 18)),
                            entry("monthCountStartDate", LocalDate.of(2000, 7, 15)),
                            entry("previousAnniversary", LocalDate.of(2026, 5, 15)), entry("nextAnniversary", LocalDate.of(2026, 6, 15)));
                });
    }

    @Test
    void aDateBeforeTheFirstAnniversaryHasNoPreviousAnniversary() {
        assertThatThrownBy(() -> ofThe15th.requireToInclude(LocalDate.of(2000, 5, 10)))
                .isInstanceOfSatisfying(NotCalculableException.class, rejection -> assertThat(rejection.getFields())
                        .containsEntry("previousAnniversary", null)
                        .containsEntry("nextAnniversary", LocalDate.of(2000, 7, 15)));
    }
}
