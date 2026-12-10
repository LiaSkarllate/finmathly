package dev.liaskarllate.finmathly.registry.security;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** A security as a list shows it, read without its event schedule. */
public record SecuritySummary(UUID id, String code, String name, String modalityCode, LocalDate maturityDate,
        Instant updatedAt, String updatedBy) {
}
