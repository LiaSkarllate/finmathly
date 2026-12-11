package dev.liaskarllate.finmathly.calculation.storage;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshot;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshotLister;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshotReader;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshotWriter;
import dev.liaskarllate.finmathly.calculation.snapshot.SnapshotLayout;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

@Repository
class DynamoDbSecuritySnapshotRepository implements SecuritySnapshotReader, SecuritySnapshotLister, SecuritySnapshotWriter {

    private static final String SECURITY_ID = "securityId";

    private final SnapshotTable table;
    private final SnapshotLayout layout;

    DynamoDbSecuritySnapshotRepository(SnapshotTables tables, SnapshotLayout layout) {
        this.table = tables.table("security_snapshot", SECURITY_ID, null);
        this.layout = layout;
    }

    SnapshotTable table() {
        return table;
    }

    @Override
    public Optional<SecuritySnapshot> find(UUID securityId) {
        return table.find(Map.of(SECURITY_ID, AttributeValue.fromS(securityId.toString()))).map(this::snapshotOf);
    }

    @Override
    public List<SecuritySnapshot> findAll() {
        return table.scan().map(this::snapshotOf).toList();
    }

    @Override
    public void saveIfNewer(SecuritySnapshot snapshot) {
        table.putIfNewer(SnapshotItems.itemOf(layout.fieldsOf(snapshot)));
    }

    private SecuritySnapshot snapshotOf(Map<String, AttributeValue> item) {
        return layout.fromFields(SnapshotItems.fieldsOf(item), SecuritySnapshot.class);
    }
}
