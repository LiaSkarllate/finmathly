package dev.liaskarllate.finmathly.registry.index;

import java.time.LocalDate;

import org.springframework.lang.Nullable;

/**
 * An index with what a response shows beside it, all read in one
 * transaction.
 *
 * @param locked              whether values or securities refer to the index
 * @param latestReferenceDate the reference date of its most recent value, null for an index without values
 */
public record IndexDetails(Index index, boolean locked, @Nullable LocalDate latestReferenceDate) {
}
