package dev.liaskarllate.finmathly.registry.security;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import dev.liaskarllate.finmathly.registry.index.Index;
import dev.liaskarllate.finmathly.registry.modality.Modality;

/**
 * Everything that a user registers in a security, its event schedule
 * included. An attribute that does not apply is null.
 */
public record SecurityAttributes(
        String code,
        String name,
        Modality modality,
        BigDecimal faceValueAtIssue,
        LocalDate issueDate,
        LocalDate compoundingStartDate,
        LocalDate adjustmentStartDate,
        LocalDate maturityDate,
        BigDecimal contractualRate,
        Index index,
        BigDecimal indexPercentage,
        AmortizationBase amortizationBase,
        List<Event> events) {
}
