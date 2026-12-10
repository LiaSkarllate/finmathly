package dev.liaskarllate.finmathly.registry.security;

import static dev.liaskarllate.finmathly.registry.api.Enums.sameName;

import java.util.List;

import org.springframework.lang.Nullable;

import dev.liaskarllate.finmathly.registry.api.model.AmortizationBaseDto;
import dev.liaskarllate.finmathly.registry.api.model.EventDto;
import dev.liaskarllate.finmathly.registry.api.model.EventTypeDto;
import dev.liaskarllate.finmathly.registry.api.model.SecurityDto;
import dev.liaskarllate.finmathly.registry.api.model.SecurityInputDto;
import dev.liaskarllate.finmathly.registry.api.model.SecuritySummaryDto;
import dev.liaskarllate.finmathly.registry.api.model.SecurityVersionSummaryDto;
import dev.liaskarllate.finmathly.registry.index.Index;
import dev.liaskarllate.finmathly.registry.modality.EventType;
import dev.liaskarllate.finmathly.registry.modality.Modality;

final class SecurityDtos {

    private SecurityDtos() {
    }

    /** Builds the attributes of the security of a body, which checks them against its rules and those of the modality. */
    static SecurityAttributes attributesOf(SecurityInputDto input, Modality modality, @Nullable Index index) {
        List<Event> events = input.getEvents().stream()
                .map(event -> new Event(event.getEventDate(), sameName(EventType.class, event.getEventType()),
                        event.getAmortizationFraction()))
                .toList();

        return new SecurityAttributes(input.getCode(), input.getName(), modality, input.getFaceValueAtIssue(),
                input.getIssueDate(), input.getCompoundingStartDate(), input.getAdjustmentStartDate(), input.getMaturityDate(),
                input.getContractualRate(), index, input.getIndexPercentage(),
                sameName(AmortizationBase.class, input.getAmortizationBase()), new EventSchedule(events));
    }

    static SecurityDto bodyOf(Security security) {
        SecurityAttributes attributes = security.getAttributes();
        Index index = attributes.index();

        return new SecurityDto()
                .id(security.getId())
                .version(security.getVersion())
                .code(attributes.code())
                .name(attributes.name())
                .modalityId(attributes.modality().getId())
                .faceValueAtIssue(attributes.faceValueAtIssue())
                .issueDate(attributes.issueDate())
                .compoundingStartDate(attributes.compoundingStartDate())
                .adjustmentStartDate(attributes.adjustmentStartDate())
                .maturityDate(attributes.maturityDate())
                .contractualRate(attributes.contractualRate())
                .indexId(index == null ? null : index.getId())
                .indexPercentage(attributes.indexPercentage())
                .amortizationBase(sameName(AmortizationBaseDto.class, attributes.amortizationBase()))
                .events(attributes.eventSchedule().events().stream()
                        .map(event -> new EventDto(event.getEventDate(), sameName(EventTypeDto.class, event.getEventType()),
                                event.getAmortizationFraction()))
                        .toList())
                .createdAt(security.getCreatedAt())
                .createdBy(security.getCreatedBy())
                .updatedAt(security.getUpdatedAt())
                .updatedBy(security.getUpdatedBy());
    }

    static SecuritySummaryDto summaryOf(SecuritySummary listed) {
        return new SecuritySummaryDto(listed.id(), listed.code(), listed.name(), listed.modalityCode(), listed.maturityDate(),
                listed.updatedAt(), listed.updatedBy());
    }

    static SecurityVersionSummaryDto summaryOf(SecurityVersion version) {
        return new SecurityVersionSummaryDto(version.version(), version.createdBy(), version.createdAt(), version.publishedAt());
    }
}
