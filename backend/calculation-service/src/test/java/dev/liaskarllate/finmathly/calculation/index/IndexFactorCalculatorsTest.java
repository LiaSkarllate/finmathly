package dev.liaskarllate.finmathly.calculation.index;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class IndexFactorCalculatorsTest {

    @Test
    void choosesTheCalculatorOfEachIndexValueType() {
        IndexFactorCalculators calculators = IndexFactorCalculators
                .readingFrom(new InMemoryIndexValueReader(UUID.randomUUID(), IndexValueType.DAILY_RATE));

        assertThat(calculators.forType(IndexValueType.MONTHLY_INDEX_NUMBER)).isInstanceOf(MonthlyIndexNumberCalculator.class);
        assertThat(calculators.forType(IndexValueType.DAILY_RATE)).isInstanceOf(DailyRateCalculator.class);
    }
}
