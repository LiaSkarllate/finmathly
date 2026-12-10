package dev.liaskarllate.finmathly.registry.index;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.registry.rule.BrokenRuleException;

class IndexValueTest {

    private static final Index IPCA = new Index("IPCA", "IPCA", IndexValueType.MONTHLY_INDEX_NUMBER);
    private static final Index DI = new Index("DI", "DI", IndexValueType.DAILY_RATE);

    // Wednesday, 10 June 2026, at noon in Brasília.
    private static final Clock JUNE_10 = Clock.fixed(Instant.parse("2026-06-10T15:00:00Z"), ZoneOffset.UTC);

    private static void assertBroken(String type, Map<String, Object> fields, ThrowingCallable creation) {
        assertThatThrownBy(creation).isInstanceOfSatisfying(BrokenRuleException.class, broken -> {
            assertThat(broken.getType()).isEqualTo(type);
            assertThat(broken.getFields()).containsExactlyInAnyOrderEntriesOf(fields);
            assertThat(broken).hasMessageContaining("Please");
        });
    }

    @Test
    void theReferenceDateOfAMonthlyIndexNumberIsTheFirstDayOfAMonth() {
        assertBroken("reference-date-not-first-of-month",
                Map.of("referenceDate", LocalDate.of(2026, 4, 2), "indexCode", "IPCA"),
                () -> new IndexValue(IPCA, LocalDate.of(2026, 4, 2), new BigDecimal("7596.09"), JUNE_10));
    }

    @Test
    void theReferenceDateOfADailyRateIsABusinessDay() {
        LocalDate corpusChristi = LocalDate.of(2026, 6, 4);
        LocalDate saturday = LocalDate.of(2026, 6, 6);

        assertBroken("reference-date-not-business-day", Map.of("referenceDate", corpusChristi, "indexCode", "DI"),
                () -> new IndexValue(DI, corpusChristi, new BigDecimal("0.1465"), JUNE_10));
        assertBroken("reference-date-not-business-day", Map.of("referenceDate", saturday, "indexCode", "DI"),
                () -> new IndexValue(DI, saturday, new BigDecimal("0.1465"), JUNE_10));
    }

    @Test
    void theReferenceDateOfADailyRateFallsInsideTheYearsOfTheHolidayCalendar() {
        LocalDate before2001 = LocalDate.of(2000, 12, 29);

        assertBroken("date-outside-holiday-calendar",
                Map.of("date", before2001, "firstCoveredDate", LocalDate.of(2001, 1, 1), "lastCoveredDate", LocalDate.of(2099, 12, 31)),
                () -> new IndexValue(DI, before2001, new BigDecimal("0.1465"), JUNE_10));
    }

    @Test
    void aMonthlyIndexNumberMayPrecedeTheYearsOfTheHolidayCalendar() {
        assertThatCode(() -> new IndexValue(IPCA, LocalDate.of(2000, 6, 1), new BigDecimal("1614.62"), JUNE_10))
                .doesNotThrowAnyException();
    }

    @Test
    void aDailyRateIsForADayUpToToday() {
        assertThatCode(() -> new IndexValue(DI, LocalDate.of(2026, 6, 10), new BigDecimal("0.1465"), JUNE_10))
                .doesNotThrowAnyException();
        assertBroken("reference-date-in-future",
                Map.of("referenceDate", LocalDate.of(2026, 6, 11), "indexCode", "DI",
                        "latestAllowedReferenceDate", LocalDate.of(2026, 6, 10)),
                () -> new IndexValue(DI, LocalDate.of(2026, 6, 11), new BigDecimal("0.1465"), JUNE_10));
    }

    @Test
    void aMonthlyIndexNumberIsForAMonthBeforeTheCurrentOne() {
        assertThatCode(() -> new IndexValue(IPCA, LocalDate.of(2026, 5, 1), new BigDecimal("7620.00"), JUNE_10))
                .doesNotThrowAnyException();
        assertBroken("reference-date-in-future",
                Map.of("referenceDate", LocalDate.of(2026, 6, 1), "indexCode", "IPCA",
                        "latestAllowedReferenceDate", LocalDate.of(2026, 5, 1)),
                () -> new IndexValue(IPCA, LocalDate.of(2026, 6, 1), new BigDecimal("7620.00"), JUNE_10));
    }

    @Test
    void todayIsTheDayInBrasiliaNotInUtc() {
        // 01:00 UTC on 11 June is still 22:00 of 10 June in Brasília.
        Clock earlyJune11InUtc = Clock.fixed(Instant.parse("2026-06-11T01:00:00Z"), ZoneOffset.UTC);

        assertBroken("reference-date-in-future",
                Map.of("referenceDate", LocalDate.of(2026, 6, 11), "indexCode", "DI",
                        "latestAllowedReferenceDate", LocalDate.of(2026, 6, 10)),
                () -> new IndexValue(DI, LocalDate.of(2026, 6, 11), new BigDecimal("0.1465"), earlyJune11InUtc));
    }

    @Test
    void aMonthlyIndexNumberIsGreaterThanZero() {
        assertBroken("index-value-out-of-range", Map.of("indexCode", "IPCA", "valueType", IndexValueType.MONTHLY_INDEX_NUMBER),
                () -> new IndexValue(IPCA, LocalDate.of(2026, 4, 1), BigDecimal.ZERO, JUNE_10));
    }

    @Test
    void aDailyRateIsGreaterThanMinusOneSoItMayBeNegative() {
        assertThatCode(() -> new IndexValue(DI, LocalDate.of(2026, 6, 9), new BigDecimal("-0.005"), JUNE_10))
                .doesNotThrowAnyException();
        assertBroken("index-value-out-of-range", Map.of("indexCode", "DI", "valueType", IndexValueType.DAILY_RATE),
                () -> new IndexValue(DI, LocalDate.of(2026, 6, 9), new BigDecimal("-1"), JUNE_10));
    }

    @Test
    void aCorrectionChangesTheValueAndKeepsItInTheRangeOfItsType() {
        IndexValue april = new IndexValue(IPCA, LocalDate.of(2026, 4, 1), new BigDecimal("7596.09"), JUNE_10);

        april.correct(new BigDecimal("7596.10"));

        assertThat(april.getValue()).isEqualTo(new BigDecimal("7596.10"));
        assertBroken("index-value-out-of-range", Map.of("indexCode", "IPCA", "valueType", IndexValueType.MONTHLY_INDEX_NUMBER),
                () -> april.correct(new BigDecimal("-7596.10")));
        assertThat(april.getValue()).isEqualTo(new BigDecimal("7596.10"));
    }
}
