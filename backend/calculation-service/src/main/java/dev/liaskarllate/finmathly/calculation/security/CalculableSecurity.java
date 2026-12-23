package dev.liaskarllate.finmathly.calculation.security;

import java.time.LocalDate;

import org.springframework.lang.Nullable;

/**
 * A security that the calculation service has received, in the latest
 * version that reached it, even one whose price it refuses.
 *
 * @param latestReferenceDate the reference date of the latest value held of its index, null without an index or
 *                            before any value of that index arrives
 */
public record CalculableSecurity(SecuritySnapshot snapshot, @Nullable LocalDate latestReferenceDate) {
}
