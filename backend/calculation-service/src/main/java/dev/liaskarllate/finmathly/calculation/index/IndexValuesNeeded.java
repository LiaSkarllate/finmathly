package dev.liaskarllate.finmathly.calculation.index;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.lang.Nullable;

import dev.liaskarllate.finmathly.calculation.cut.IntermediateCut;
import dev.liaskarllate.finmathly.calculation.rejection.NotCalculableException;

/** The values of an index that one index factor needs, read once, and the period factors that they give. */
final class IndexValuesNeeded {

    private final IndexValueReader reader;
    private final UUID indexId;
    private final LocalDate neededFor;
    private final Map<LocalDate, BigDecimal> valueByReferenceDate;

    /**
     * @param firstReferenceDate the reference date of the first value needed
     * @param afterLast          the day after the reference date of the last value needed
     * @param neededFor          the date whose index factor needs the values
     */
    IndexValuesNeeded(IndexValueReader reader, UUID indexId, LocalDate firstReferenceDate, LocalDate afterLast,
            LocalDate neededFor) {
        this.reader = reader;
        this.indexId = indexId;
        this.neededFor = neededFor;
        this.valueByReferenceDate = reader.findBetween(indexId, firstReferenceDate, afterLast).stream()
                .collect(Collectors.toMap(IndexValue::referenceDate, IndexValue::value));
    }

    /**
     * Returns the value of a reference date. Rejects a value that is not
     * held, whether it is not registered or has not reached the service yet.
     *
     * @param latestUsableDate says, for the reference date of a missing value, the latest date whose index factor
     *                         does not need that value, or null when there is none
     */
    BigDecimal on(LocalDate referenceDate, Function<LocalDate, LocalDate> latestUsableDate) {
        BigDecimal value = valueByReferenceDate.get(referenceDate);
        if (value == null) {
            throw missing(referenceDate, latestUsableDate.apply(referenceDate));
        }
        return value;
    }

    private NotCalculableException missing(LocalDate referenceDate, @Nullable LocalDate latestUsableDate) {
        LocalDate latestReferenceDate = reader.findLatestReferenceDate(indexId).orElse(null);
        Map<String, Object> fields = new HashMap<>();
        fields.put("missingReferenceDate", referenceDate);
        fields.put("date", neededFor);
        fields.put("latestReferenceDate", latestReferenceDate);
        fields.put("latestUsableDate", latestUsableDate);

        return new NotCalculableException("index-value-missing",
                "The index has no value for the reference date " + referenceDate + ", needed for " + neededFor + "."
                        + (latestReferenceDate == null ? " It has no value yet." : " Its latest value is for " + latestReferenceDate + ".")
                        + " Please register that value" + (latestUsableDate == null ? "." : ", or use a calculation date up to " + latestUsableDate + "."),
                fields);
    }

    /**
     * Returns the period factor of a variation, 1 plus the index percentage
     * of the variation, cut. Rejects a factor that is zero or negative.
     *
     * @param variation     the variation of the period, already cut
     * @param referenceDate the reference date of the value that ends the period
     */
    static BigDecimal periodFactor(BigDecimal variation, BigDecimal indexPercentage, LocalDate referenceDate, IntermediateCut cut) {
        BigDecimal periodFactor = cut.apply(BigDecimal.ONE.add(indexPercentage.multiply(variation, MathContext.DECIMAL128)));
        if (periodFactor.signum() <= 0) {
            throw new NotCalculableException("index-period-factor-not-positive",
                    "The period factor of the index for the reference date " + referenceDate + " is " + periodFactor.toPlainString()
                            + ", and a factor that is zero or negative cannot enter the index factor."
                            + " Please check the values of the index and the index percentage of the security.",
                    Map.of("referenceDate", referenceDate));
        }
        return periodFactor;
    }
}
