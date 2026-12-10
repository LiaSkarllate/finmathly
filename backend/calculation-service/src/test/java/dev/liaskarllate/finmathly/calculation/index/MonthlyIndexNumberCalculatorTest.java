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

class MonthlyIndexNumberCalculatorTest {

    private static final UUID IPCA = UUID.fromString("0192f4a0-3b1d-7e5c-8a27-4d6f9e1c2b84");
    private static final LocalDate DECEMBER_15 = LocalDate.of(2025, 12, 15);
    private static final LocalDate JANUARY_15 = LocalDate.of(2026, 1, 15);
    private static final LocalDate FEBRUARY_15 = LocalDate.of(2026, 2, 15);
    private static final LocalDate MARCH_15 = LocalDate.of(2026, 3, 15);
    private static final BigDecimal WHOLE = new BigDecimal("1.00");
    private static final IntermediateCut TRUNCATED_AT_14 = new IntermediateCut(CutRule.TRUNCATE, 14, "NTN-B");

    private final InMemoryIndexValueReader values = new InMemoryIndexValueReader(IPCA, IndexValueType.MONTHLY_INDEX_NUMBER)
            .with("2025-11-01", "990")
            .with("2025-12-01", "1000")
            .with("2026-01-01", "1010")
            .with("2026-02-01", "1020.1");
    private final IndexFactorCalculator calculator = new MonthlyIndexNumberCalculator(values);

    private BigDecimal indexFactor(LocalDate start, LocalDate end, BigDecimal indexPercentage, IntermediateCut cut) {
        return calculator.indexFactor(IPCA, DECEMBER_15, start, end, indexPercentage, cut);
    }

    @Test
    void theMonthFrom15JanuaryTo15FebruaryUsesTheValuesOfDecemberAndJanuary() {
        assertThat(indexFactor(JANUARY_15, FEBRUARY_15, WHOLE, TRUNCATED_AT_14).toPlainString()).isEqualTo("1.01000000000000");
    }

    @Test
    void theIndexFactorIsTheProductOfThePeriodFactors() {
        assertThat(indexFactor(DECEMBER_15, MARCH_15, WHOLE, TRUNCATED_AT_14).toPlainString()).isEqualTo("1.03040404040404");
        assertThat(indexFactor(JANUARY_15, MARCH_15, WHOLE, TRUNCATED_AT_14).toPlainString()).isEqualTo("1.02010000000000");
    }

    @Test
    void theProductIsCutAfterEachPeriodFactor() {
        InMemoryIndexValueReader risingNinePercentAMonth = new InMemoryIndexValueReader(IPCA, IndexValueType.MONTHLY_INDEX_NUMBER)
                .with("2025-11-01", "1000")
                .with("2025-12-01", "1090")
                .with("2026-01-01", "1188.1")
                .with("2026-02-01", "1295.029");
        IntermediateCut truncatedAtTwoPlaces = new IntermediateCut(CutRule.TRUNCATE, 2, "NTN-B");

        BigDecimal indexFactor = new MonthlyIndexNumberCalculator(risingNinePercentAMonth).indexFactor(IPCA, DECEMBER_15, DECEMBER_15, MARCH_15,
                WHOLE, truncatedAtTwoPlaces);

        // 1.09 x 1.09 is 1.1881, cut to 1.18, and 1.18 x 1.09 is 1.2862. A product cut only at its end would be 1.295029, cut to 1.29.
        assertThat(indexFactor.toPlainString()).isEqualTo("1.28");
    }

    @Test
    void theIndexPercentageAppliesToEachVariationBeforeTheOneIsAdded() {
        assertThat(indexFactor(JANUARY_15, MARCH_15, new BigDecimal("0.5"), TRUNCATED_AT_14).toPlainString())
                .isEqualTo("1.01002500000000");
    }

    @Test
    void theFactorOfNoPeriodIsOneAndNeedsNoValue() {
        IndexFactorCalculator withoutValues = new MonthlyIndexNumberCalculator(new InMemoryIndexValueReader(IPCA, IndexValueType.MONTHLY_INDEX_NUMBER));

        assertThat(withoutValues.indexFactor(IPCA, DECEMBER_15, JANUARY_15, JANUARY_15, WHOLE, TRUNCATED_AT_14).toPlainString())
                .isEqualTo("1.00000000000000");
    }

    @Test
    void aVariationIsCutOnceAfterTheOneIsSubtracted() {
        InMemoryIndexValueReader falling = new InMemoryIndexValueReader(IPCA, IndexValueType.MONTHLY_INDEX_NUMBER)
                .with("2025-12-01", "1000")
                .with("2026-01-01", "995");
        IntermediateCut truncatedAtTwoPlaces = new IntermediateCut(CutRule.TRUNCATE, 2, "NTN-B");

        BigDecimal indexFactor = new MonthlyIndexNumberCalculator(falling).indexFactor(IPCA, DECEMBER_15, JANUARY_15, FEBRUARY_15, WHOLE,
                truncatedAtTwoPlaces);

        assertThat(indexFactor.toPlainString()).isEqualTo("1.00");
    }

    @Test
    void aValueLeftUncutKeepsTheWorkingPrecision() {
        assertThat(indexFactor(DECEMBER_15, JANUARY_15, WHOLE, new IntermediateCut(CutRule.NONE, null, "NTN-B")))
                .isEqualTo(new BigDecimal("1.010101010101010101010101010101010"));
    }

    @Test
    void rejectsAStartOrAnEndThatIsNotAMonthlyAnniversary() {
        assertThatThrownBy(() -> indexFactor(JANUARY_15, LocalDate.of(2026, 2, 16), WHOLE, TRUNCATED_AT_14))
                .isInstanceOfSatisfying(NotCalculableException.class, rejection -> {
                    assertThat(rejection.getType()).isEqualTo("calculation-date-not-monthly-anniversary");
                    assertThat(rejection.getFields()).containsOnly(entry("date", LocalDate.of(2026, 2, 16)),
                            entry("monthCountStartDate", DECEMBER_15),
                            entry("previousAnniversary", FEBRUARY_15), entry("nextAnniversary", MARCH_15));
                });
        assertThatThrownBy(() -> indexFactor(LocalDate.of(2026, 1, 14), FEBRUARY_15, WHOLE, TRUNCATED_AT_14))
                .isInstanceOf(NotCalculableException.class);
    }

    @Test
    void rejectsAValueNotYetPublishedAndNamesTheLatestUsableAnniversary() {
        assertThatThrownBy(() -> indexFactor(JANUARY_15, LocalDate.of(2026, 4, 15), WHOLE, TRUNCATED_AT_14))
                .isInstanceOfSatisfying(NotCalculableException.class, rejection -> {
                    assertThat(rejection.getType()).isEqualTo("index-value-missing");
                    assertThat(rejection.getFields()).containsOnly(
                            entry("missingReferenceDate", LocalDate.of(2026, 3, 1)),
                            entry("date", LocalDate.of(2026, 4, 15)),
                            entry("latestReferenceDate", LocalDate.of(2026, 2, 1)),
                            entry("latestUsableDate", MARCH_15));
                });
    }

    @Test
    void rejectsAValueMissingAmongTheValuesHeld() {
        InMemoryIndexValueReader withAGap = new InMemoryIndexValueReader(IPCA, IndexValueType.MONTHLY_INDEX_NUMBER)
                .with("2025-12-01", "1000")
                .with("2026-02-01", "1020.1");

        assertThatThrownBy(() -> new MonthlyIndexNumberCalculator(withAGap).indexFactor(IPCA, DECEMBER_15, JANUARY_15, MARCH_15, WHOLE,
                TRUNCATED_AT_14))
                .isInstanceOfSatisfying(NotCalculableException.class, rejection -> assertThat(rejection.getFields())
                        .containsEntry("missingReferenceDate", LocalDate.of(2026, 1, 1))
                        .containsEntry("date", MARCH_15)
                        .containsEntry("latestReferenceDate", LocalDate.of(2026, 2, 1))
                        .containsEntry("latestUsableDate", JANUARY_15));
    }

    @Test
    void anIndexWithoutValuesHasNoLatestReferenceDateAndNoUsableDate() {
        IndexFactorCalculator withoutValues = new MonthlyIndexNumberCalculator(new InMemoryIndexValueReader(IPCA, IndexValueType.MONTHLY_INDEX_NUMBER));

        assertThatThrownBy(() -> withoutValues.indexFactor(IPCA, DECEMBER_15, DECEMBER_15, JANUARY_15, WHOLE, TRUNCATED_AT_14))
                .isInstanceOfSatisfying(NotCalculableException.class, rejection -> assertThat(rejection.getFields())
                        .containsEntry("missingReferenceDate", LocalDate.of(2025, 11, 1))
                        .containsEntry("latestReferenceDate", null)
                        .containsEntry("latestUsableDate", null));
    }

    @Test
    void rejectsAPeriodFactorThatIsZeroOrNegative() {
        InMemoryIndexValueReader collapsing = new InMemoryIndexValueReader(IPCA, IndexValueType.MONTHLY_INDEX_NUMBER)
                .with("2025-12-01", "1000")
                .with("2026-01-01", "400");

        assertThatThrownBy(() -> new MonthlyIndexNumberCalculator(collapsing).indexFactor(IPCA, DECEMBER_15, JANUARY_15, FEBRUARY_15,
                new BigDecimal("2"), TRUNCATED_AT_14))
                .isInstanceOfSatisfying(NotCalculableException.class, rejection -> {
                    assertThat(rejection.getType()).isEqualTo("index-period-factor-not-positive");
                    assertThat(rejection.getFields()).containsOnly(entry("referenceDate", LocalDate.of(2026, 1, 1)));
                });
    }

    @Test
    void rejectsAnEndBeforeTheStart() {
        assertThatThrownBy(() -> indexFactor(FEBRUARY_15, JANUARY_15, WHOLE, TRUNCATED_AT_14)).isInstanceOf(IllegalArgumentException.class);
    }
}
