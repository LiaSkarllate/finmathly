package dev.liaskarllate.finmathly.calculation.index;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;

/** Index values kept in memory, for the tests of the calculation. */
public class InMemoryIndexValueReader implements IndexValueReader {

    private final TreeMap<LocalDate, IndexValue> valueByReferenceDate = new TreeMap<>();
    private final UUID indexId;
    private final IndexValueType valueType;

    public InMemoryIndexValueReader(UUID indexId, IndexValueType valueType) {
        this.indexId = indexId;
        this.valueType = valueType;
    }

    public InMemoryIndexValueReader with(String referenceDate, String value) {
        LocalDate date = LocalDate.parse(referenceDate);
        valueByReferenceDate.put(date, new IndexValue(indexId, "INDEX", date, valueType, new BigDecimal(value), 1));
        return this;
    }

    @Override
    public List<IndexValue> findBetween(UUID indexId, LocalDate start, LocalDate end) {
        if (!indexId.equals(this.indexId) || !start.isBefore(end)) {
            return List.of();
        }
        return valueByReferenceDate.subMap(start, end).values().stream()
                .sorted(Comparator.comparing(IndexValue::referenceDate))
                .toList();
    }

    @Override
    public Optional<LocalDate> findLatestReferenceDate(UUID indexId) {
        return indexId.equals(this.indexId) && !valueByReferenceDate.isEmpty() ? Optional.of(valueByReferenceDate.lastKey()) : Optional.empty();
    }
}
