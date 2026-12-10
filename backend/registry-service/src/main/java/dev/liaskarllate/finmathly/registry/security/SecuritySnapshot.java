package dev.liaskarllate.finmathly.registry.security;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import dev.liaskarllate.finmathly.registry.index.Index;
import dev.liaskarllate.finmathly.registry.index.IndexValueType;
import dev.liaskarllate.finmathly.registry.modality.Category;
import dev.liaskarllate.finmathly.registry.modality.CutRule;
import dev.liaskarllate.finmathly.registry.modality.DayCountConvention;
import dev.liaskarllate.finmathly.registry.modality.DaysOverFixedBase;
import dev.liaskarllate.finmathly.registry.modality.EventType;
import dev.liaskarllate.finmathly.registry.modality.IndexFactorApplication;
import dev.liaskarllate.finmathly.registry.modality.Modality;
import dev.liaskarllate.finmathly.registry.modality.ModalityRules;

/**
 * The security snapshot: the copy of a security at one version, with what
 * the calculation needs from it, from its modality, from its index and from
 * its event schedule. Its components are the fields of the contract that the
 * two services share, so a change to them must stay backward compatible. A
 * component that does not apply is null.
 */
public record SecuritySnapshot(
        UUID securityId,
        int version,
        String code,
        String name,
        UUID modalityId,
        String modalityCode,
        Category category,
        IndexFactorApplication indexFactorApplication,
        boolean hasContractualRate,
        DayCountConvention contractualRateDayCountConvention,
        DaysOverFixedBase marketRateDayCountConvention,
        Integer inputDecimalPlaces,
        CutRule intermediateCutRule,
        Integer intermediateDecimalPlaces,
        CutRule outputCutRule,
        Integer outputDecimalPlaces,
        BigDecimal faceValueAtIssue,
        LocalDate issueDate,
        LocalDate adjustmentStartDate,
        LocalDate compoundingStartDate,
        LocalDate maturityDate,
        BigDecimal contractualRate,
        UUID indexId,
        String indexCode,
        IndexValueType indexValueType,
        BigDecimal indexPercentage,
        AmortizationBase amortizationBase,
        List<ScheduledEvent> events) {

    /** An event of the event schedule, in the order of the schedule. */
    public record ScheduledEvent(LocalDate eventDate, EventType eventType, BigDecimal amortizationFraction) {
    }

    public static SecuritySnapshot of(Security security) {
        SecurityAttributes attributes = security.getAttributes();
        Modality modality = attributes.modality();
        ModalityRules rules = modality.getRules();
        Index index = attributes.index();
        boolean indexed = index != null;

        return new SecuritySnapshot(security.getId(), security.getVersion(), attributes.code(), attributes.name(),
                modality.getId(), modality.getCode(), rules.category(), rules.indexFactorApplication(),
                rules.hasContractualRate(), rules.contractualRateDayCountConvention(), rules.marketRateDayCountConvention(),
                rules.inputDecimalPlaces(), rules.intermediateCutRule(), rules.intermediateDecimalPlaces(),
                rules.outputCutRule(), rules.outputDecimalPlaces(), attributes.faceValueAtIssue(), attributes.issueDate(),
                attributes.adjustmentStartDate(), attributes.compoundingStartDate(), attributes.maturityDate(),
                attributes.contractualRate(), indexed ? index.getId() : null, indexed ? index.getCode() : null,
                indexed ? index.getValueType() : null, attributes.indexPercentage(), attributes.amortizationBase(),
                attributes.eventSchedule().events().stream()
                        .map(event -> new ScheduledEvent(event.getEventDate(), event.getEventType(), event.getAmortizationFraction()))
                        .toList());
    }
}
