package dev.liaskarllate.finmathly.registry.index;

import static dev.liaskarllate.finmathly.registry.api.Enums.sameName;

import java.time.LocalDate;

import org.springframework.lang.Nullable;

import dev.liaskarllate.finmathly.registry.api.model.IndexDto;
import dev.liaskarllate.finmathly.registry.api.model.IndexInputDto;
import dev.liaskarllate.finmathly.registry.api.model.IndexSummaryDto;
import dev.liaskarllate.finmathly.registry.api.model.IndexValueTypeDto;

final class IndexDtos {

    private IndexDtos() {
    }

    static IndexValueType valueTypeOf(IndexInputDto input) {
        return sameName(IndexValueType.class, input.getValueType());
    }

    static IndexDto bodyOf(Index index, boolean locked, @Nullable LocalDate latestReferenceDate) {
        return new IndexDto()
                .id(index.getId())
                .version(index.getVersion())
                .locked(locked)
                .latestReferenceDate(latestReferenceDate)
                .code(index.getCode())
                .name(index.getName())
                .valueType(sameName(IndexValueTypeDto.class, index.getValueType()))
                .createdAt(index.getCreatedAt())
                .createdBy(index.getCreatedBy())
                .updatedAt(index.getUpdatedAt())
                .updatedBy(index.getUpdatedBy());
    }

    static IndexSummaryDto summaryOf(IndexWithLatestReferenceDate listed) {
        Index index = listed.index();

        return new IndexSummaryDto(index.getId(), index.getCode(), index.getName(),
                sameName(IndexValueTypeDto.class, index.getValueType()), listed.latestReferenceDate(), index.getUpdatedAt(),
                index.getUpdatedBy());
    }
}
