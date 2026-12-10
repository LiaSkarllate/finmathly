package dev.liaskarllate.finmathly.calculation.storage;

import static org.assertj.core.api.Assertions.assertThat;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

/** Empties a table of the tests before a test writes to it. */
final class TestTables {

    private TestTables() {
    }

    static void empty(DynamoDbClient dynamoDb, SnapshotTable table) {
        // A table of the local services holds data that no test may delete.
        assertThat(table.name()).startsWith("test_");
        dynamoDb.deleteTable(request -> request.tableName(table.name()));
        dynamoDb.waiter().waitUntilTableNotExists(request -> request.tableName(table.name()));
        table.createIfMissing();
    }
}
