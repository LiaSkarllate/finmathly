package dev.liaskarllate.finmathly.calculation.index;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface IndexValueReader extends LatestReferenceDateReader {

    /** Returns the values from start to end, in the order of their reference date: start is included, end is not. */
    List<IndexValue> findBetween(UUID indexId, LocalDate start, LocalDate end);
}
