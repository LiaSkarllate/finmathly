package dev.liaskarllate.finmathly.registry.index;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * The index value snapshot: the copy of an index value at one version, with
 * what the calculation needs from it. Its components are the fields of the
 * contract that the two services share, so a change to them must stay
 * backward compatible.
 */
public record IndexValueSnapshot(UUID indexId, String indexCode, LocalDate referenceDate, IndexValueType valueType,
        BigDecimal value, int version) {

    public static IndexValueSnapshot of(IndexValue indexValue) {
        Index index = indexValue.getIndex();

        return new IndexValueSnapshot(index.getId(), index.getCode(), indexValue.getReferenceDate(), index.getValueType(),
                indexValue.getValue(), indexValue.getVersion());
    }
}
