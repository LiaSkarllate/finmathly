package dev.liaskarllate.finmathly.calculation.index;

import org.springframework.stereotype.Component;

@Component
public class IndexFactorCalculators {

    private final MonthlyIndexNumberCalculator monthlyIndexNumberCalculator;
    private final DailyRateCalculator dailyRateCalculator;

    IndexFactorCalculators(MonthlyIndexNumberCalculator monthlyIndexNumberCalculator, DailyRateCalculator dailyRateCalculator) {
        this.monthlyIndexNumberCalculator = monthlyIndexNumberCalculator;
        this.dailyRateCalculator = dailyRateCalculator;
    }

    public static IndexFactorCalculators readingFrom(IndexValueReader indexValueReader) {
        return new IndexFactorCalculators(new MonthlyIndexNumberCalculator(indexValueReader), new DailyRateCalculator(indexValueReader));
    }

    public IndexFactorCalculator forType(IndexValueType indexValueType) {
        return switch (indexValueType) {
            case MONTHLY_INDEX_NUMBER -> monthlyIndexNumberCalculator;
            case DAILY_RATE -> dailyRateCalculator;
        };
    }
}
