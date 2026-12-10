package dev.liaskarllate.finmathly.calculation.index;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * An index value at one version, as its index value snapshot carries it.
 *
 * @param referenceDate the first day of the month of a monthly index number, or the business day of a daily rate
 */
public record IndexValue(UUID indexId, String indexCode, LocalDate referenceDate, IndexValueType valueType, BigDecimal value,
        int version) {

    /** Rejects an index value without one of its fields, with a NullPointerException that names the field. */
    public IndexValue {
        Objects.requireNonNull(indexId, "indexId");
        Objects.requireNonNull(indexCode, "indexCode");
        Objects.requireNonNull(referenceDate, "referenceDate");
        Objects.requireNonNull(valueType, "valueType");
        Objects.requireNonNull(value, "value");
    }
}
