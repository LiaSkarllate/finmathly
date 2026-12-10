package dev.liaskarllate.finmathly.registry.security;

import java.time.Instant;

import org.springframework.lang.Nullable;

/**
 * One version of a security as its history lists it, read without its
 * security snapshot.
 *
 * @param createdBy   who saved the version
 * @param createdAt   when the version was saved
 * @param publishedAt when its snapshot was sent to the queue, or null while it waits
 */
public record SecurityVersion(int version, String createdBy, Instant createdAt, @Nullable Instant publishedAt) {
}
