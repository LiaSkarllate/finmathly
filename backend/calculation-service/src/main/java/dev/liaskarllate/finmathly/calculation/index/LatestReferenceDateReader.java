package dev.liaskarllate.finmathly.calculation.index;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface LatestReferenceDateReader {

    Optional<LocalDate> findLatestReferenceDate(UUID indexId);
}
