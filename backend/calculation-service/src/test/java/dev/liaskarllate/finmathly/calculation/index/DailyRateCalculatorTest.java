package dev.liaskarllate.finmathly.calculation.index;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.calculation.cut.CutRule;
import dev.liaskarllate.finmathly.calculation.cut.IntermediateCut;
import dev.liaskarllate.finmathly.calculation.rejection.NotCalculableException;

class DailyRateCalculatorTest {

    private static final UUID DI = UUID.fromString("0192f4a0-3b1d-7e5c-8a27-4d6f9e1c2b99");
    private static final LocalDate THURSDAY = LocalDate.of(2026, 4, 16);
    private static final LocalDate FRIDAY = LocalDate.of(2026, 4, 17);
    private static final LocalDate MONDAY = LocalDate.of(2026, 4, 20);
    private static final LocalDate TIRADENTES = LocalDate.of(2026, 4, 21);
    private static final LocalDate WEDNESDAY = LocalDate.of(2026, 4, 22);
    private static final BigDecimal WHOLE = new BigDecimal("1.00");
    private static final IntermediateCut TRUNCATED_AT_14 = new IntermediateCut(CutRule.TRUNCATE, 14, "DEBENTURE-DI");
    private static final IntermediateCut UNCUT = new IntermediateCut(CutRule.NONE, null, "DEBENTURE-DI");

    private final InMemoryIndexValueReader rates = new InMemoryIndexValueReader(DI, IndexValueType.DAILY_RATE)
            .with("2026-04-16", "0.10")
            .with("2026-04-17", "0.12")
            .with("2026-04-20", "0.10");
    private final IndexFactorCalculator calculator = new DailyRateCalculator(rates);

    private BigDecimal indexFactor(LocalDate start, LocalDate end, BigDecimal indexPercentage, IntermediateCut cut) {
        return calculator.indexFactor(DI, null, start, end, indexPercentage, cut);
    }

    @Test
    void aBusinessDayCompoundsItsAnnualRateOverOneDayOutOf252() {
        assertThat(indexFactor(THURSDAY, FRIDAY, WHOLE, TRUNCATED_AT_14).toPlainString()).isEqualTo("1.00037828653153");
    }

    @Test
    void theIndexFactorIsTheProductOfTheDailyPeriodFactors() {
        assertThat(indexFactor(THURSDAY, MONDAY, WHOLE, TRUNCATED_AT_14).toPlainString()).isEqualTo("1.00082827483470");
    }

    @Test
    void theIndexPercentageAppliesToEachDailyVariation() {
        assertThat(indexFactor(THURSDAY, FRIDAY, new BigDecimal("1.2"), TRUNCATED_AT_14).toPlainString()).isEqualTo("1.00045394383783");
    }

    @Test
    void aWeekendOrAHolidayHasNoPeriodAndNeedsNoRate() {
        assertThat(indexFactor(FRIDAY, MONDAY, WHOLE, TRUNCATED_AT_14))
                .isEqualTo(indexFactor(FRIDAY, LocalDate.of(2026, 4, 18), WHOLE, TRUNCATED_AT_14));
        assertThat(indexFactor(MONDAY, WEDNESDAY, WHOLE, TRUNCATED_AT_14)).isEqualTo(indexFactor(MONDAY, TIRADENTES, WHOLE, TRUNCATED_AT_14));
    }

    @Test
    void theFactorOfNoPeriodIsOne() {
        assertThat(indexFactor(THURSDAY, THURSDAY, WHOLE, TRUNCATED_AT_14).toPlainString()).isEqualTo("1.00000000000000");
        assertThat(indexFactor(LocalDate.of(2026, 4, 18), MONDAY, WHOLE, TRUNCATED_AT_14).toPlainString()).isEqualTo("1.00000000000000");
    }

    @Test
    void aYearOf252BusinessDaysAtOneRateCompoundsToThatRateWhenLeftUncut() {
        InMemoryIndexValueReader flat = new InMemoryIndexValueReader(DI, IndexValueType.DAILY_RATE);
        LocalDate start = LocalDate.of(2026, 1, 2);
        LocalDate end = LocalDate.of(2027, 1, 7);
        start.datesUntil(end).forEach(day -> flat.with(day.toString(), "0.10"));

        BigDecimal indexFactor = new DailyRateCalculator(flat).indexFactor(DI, null, start, end, WHOLE, UNCUT);

        assertThat(indexFactor.subtract(new BigDecimal("1.1")).abs()).isLessThan(new BigDecimal("1E-30"));
    }

    @Test
    void theProductIsCutAfterEachPeriodFactor() {
        InMemoryIndexValueReader flat = new InMemoryIndexValueReader(DI, IndexValueType.DAILY_RATE);
        LocalDate start = LocalDate.of(2026, 1, 2);
        LocalDate end = LocalDate.of(2027, 1, 7);
        start.datesUntil(end).forEach(day -> flat.with(day.toString(), "0.10"));
        IntermediateCut truncatedAtEightPlaces = new IntermediateCut(CutRule.TRUNCATE, 8, "DEBENTURE-DI");

        BigDecimal indexFactor = new DailyRateCalculator(flat).indexFactor(DI, null, start, end, WHOLE, truncatedAtEightPlaces);

        // Each of the 252 period factors is 1.00037828. Their product cut only at its end would be 1.09999819.
        assertThat(indexFactor.toPlainString()).isEqualTo("1.09999687");
    }

    @Test
    void aVariationIsCutOnceAfterTheOneIsSubtracted() {
        InMemoryIndexValueReader negative = new InMemoryIndexValueReader(DI, IndexValueType.DAILY_RATE).with("2026-04-16", "-0.10");
        IntermediateCut truncatedAtTwoPlaces = new IntermediateCut(CutRule.TRUNCATE, 2, "DEBENTURE-DI");

        BigDecimal indexFactor = new DailyRateCalculator(negative).indexFactor(DI, null, THURSDAY, FRIDAY, WHOLE, truncatedAtTwoPlaces);

        assertThat(indexFactor.toPlainString()).isEqualTo("1.00");
    }

    @Test
    void rejectsARateThatIsNotHeldAndNamesTheLatestUsableDate() {
        assertThatThrownBy(() -> indexFactor(THURSDAY, LocalDate.of(2026, 4, 24), WHOLE, TRUNCATED_AT_14))
                .isInstanceOfSatisfying(NotCalculableException.class, rejection -> {
                    assertThat(rejection.getType()).isEqualTo("index-value-missing");
                    assertThat(rejection.getFields()).containsOnly(
                            entry("missingReferenceDate", WEDNESDAY),
                            entry("date", LocalDate.of(2026, 4, 24)),
                            entry("latestReferenceDate", MONDAY),
                            entry("latestUsableDate", WEDNESDAY));
                });
    }

    @Test
    void rejectsAPeriodFactorThatIsZeroOrNegative() {
        InMemoryIndexValueReader collapsing = new InMemoryIndexValueReader(DI, IndexValueType.DAILY_RATE).with("2026-04-16", "-0.99");

        assertThatThrownBy(() -> new DailyRateCalculator(collapsing).indexFactor(DI, null, THURSDAY, FRIDAY, new BigDecimal("60"), TRUNCATED_AT_14))
                .isInstanceOfSatisfying(NotCalculableException.class, rejection -> {
                    assertThat(rejection.getType()).isEqualTo("index-period-factor-not-positive");
                    assertThat(rejection.getFields()).containsOnly(entry("referenceDate", THURSDAY));
                });
    }

    @Test
    void rejectsACountOfBusinessDaysThatNeedsADateOutsideTheHolidayCalendar() {
        assertThatThrownBy(() -> indexFactor(LocalDate.of(2099, 12, 31), LocalDate.of(2100, 1, 5), WHOLE, TRUNCATED_AT_14))
                .isInstanceOfSatisfying(NotCalculableException.class,
                        rejection -> assertThat(rejection.getType()).isEqualTo("date-outside-holiday-calendar"));
    }
}
