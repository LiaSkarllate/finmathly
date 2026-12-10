package dev.liaskarllate.finmathly.calculation.storage;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import dev.liaskarllate.finmathly.calculation.index.IndexValue;
import dev.liaskarllate.finmathly.calculation.index.IndexValueReader;
import dev.liaskarllate.finmathly.calculation.index.IndexValueWriter;
import dev.liaskarllate.finmathly.calculation.snapshot.SnapshotFormat;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

@Repository
class DynamoDbIndexValueRepository implements IndexValueReader, IndexValueWriter {

    private static final String INDEX_ID = "indexId";
    private static final String REFERENCE_DATE = "referenceDate";
    private static final Map<String, String> KEY_NAMES = Map.of("#indexId", INDEX_ID, "#referenceDate", REFERENCE_DATE);

    private final SnapshotTable table;
    private final SnapshotFormat format;

    DynamoDbIndexValueRepository(SnapshotTables tables, SnapshotFormat format) {
        this.table = tables.table("index_value_snapshot", INDEX_ID, REFERENCE_DATE);
        this.format = format;
    }

    SnapshotTable table() {
        return table;
    }

    @Override
    public List<IndexValue> findBetween(UUID indexId, LocalDate start, LocalDate end) {
        if (!start.isBefore(end)) {
            return List.of();
        }
        // A range of a key takes in both of its ends, so it ends on the day before the end.
        return table.query(query -> query
                .keyConditionExpression("#indexId = :indexId AND #referenceDate BETWEEN :start AND :dayBeforeEnd")
                .expressionAttributeNames(KEY_NAMES)
                .expressionAttributeValues(Map.of(":indexId", text(indexId), ":start", text(start), ":dayBeforeEnd", text(end.minusDays(1)))))
                .map(item -> format.fromFields(SnapshotItems.fieldsOf(item), IndexValue.class))
                .toList();
    }

    @Override
    public Optional<LocalDate> findLatestReferenceDate(UUID indexId) {
        return table.query(query -> query
                .keyConditionExpression("#indexId = :indexId")
                .expressionAttributeNames(KEY_NAMES)
                .expressionAttributeValues(Map.of(":indexId", text(indexId)))
                .projectionExpression("#referenceDate")
                .scanIndexForward(false)
                .limit(1))
                .findFirst()
                .map(item -> LocalDate.parse(item.get(REFERENCE_DATE).s()));
    }

    @Override
    public void saveIfNewer(IndexValue indexValue) {
        table.putIfNewer(SnapshotItems.itemOf(format.fieldsOf(indexValue)));
    }

    private static AttributeValue text(Object keyValue) {
        return AttributeValue.fromS(keyValue.toString());
    }
}
