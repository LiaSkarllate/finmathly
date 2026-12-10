package dev.liaskarllate.finmathly.registry.index;

import dev.liaskarllate.finmathly.registry.api.model.IndexValueDto;
import dev.liaskarllate.finmathly.registry.api.model.IndexValueVersionDto;

final class IndexValueDtos {

    private IndexValueDtos() {
    }

    static IndexValueDto bodyOf(IndexValue indexValue) {
        return new IndexValueDto(indexValue.getCreatedAt(), indexValue.getCreatedBy(), indexValue.getUpdatedAt(),
                indexValue.getUpdatedBy(), indexValue.getReferenceDate(), indexValue.getValue(), indexValue.getVersion());
    }

    static IndexValueVersionDto bodyOf(IndexValueVersion version) {
        return new IndexValueVersionDto(version.version(), version.value(), version.createdBy(), version.createdAt(),
                version.publishedAt());
    }
}
