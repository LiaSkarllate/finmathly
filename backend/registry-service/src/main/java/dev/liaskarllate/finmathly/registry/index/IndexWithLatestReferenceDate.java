package dev.liaskarllate.finmathly.registry.index;

import java.time.LocalDate;

/**
 * An index as a list shows it.
 *
 * @param latestReferenceDate the reference date of the most recent value of the index, or null for an index without values
 */
public record IndexWithLatestReferenceDate(Index index, LocalDate latestReferenceDate) {
}
