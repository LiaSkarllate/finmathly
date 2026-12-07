package dev.liaskarllate.finmathly.registry.index;

import java.math.BigDecimal;
import java.time.Instant;

import org.springframework.lang.Nullable;

/**
 * One version of an index value, as its history shows it.
 *
 * @param createdBy   who saved the version
 * @param createdAt   when the version was saved
 * @param publishedAt when its snapshot was sent to the queue, or null while it waits
 */
public record IndexValueVersion(int version, BigDecimal value, String createdBy, Instant createdAt, @Nullable Instant publishedAt) {

    static IndexValueVersion of(IndexValueHistory row, IndexValueSnapshot snapshot) {
        return new IndexValueVersion(row.getVersion(), snapshot.value(), row.getCreatedBy(), row.getCreatedAt(),
                row.getPublishedAt());
    }
}
