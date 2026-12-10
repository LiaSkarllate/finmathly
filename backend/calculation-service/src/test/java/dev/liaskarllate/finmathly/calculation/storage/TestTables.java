package dev.liaskarllate.finmathly.calculation.storage;

import static org.assertj.core.api.Assertions.assertThat;

import org.springframework.context.ApplicationContext;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

/** Empties the tables of the tests before a test writes to them. */
public final class TestTables {

    private TestTables() {
    }

    /** Empties the two tables of the service that the context of a test runs. */
    public static void emptyAll(ApplicationContext context) {
        DynamoDbClient dynamoDb = context.getBean(DynamoDbClient.class);
        empty(dynamoDb, context.getBean(DynamoDbSecuritySnapshotRepository.class).table());
        empty(dynamoDb, context.getBean(DynamoDbIndexValueRepository.class).table());
    }

    static void empty(DynamoDbClient dynamoDb, SnapshotTable table) {
        // A table of the local services holds data that no test may delete.
        assertThat(table.name()).startsWith("test_");
        dynamoDb.deleteTable(request -> request.tableName(table.name()));
        dynamoDb.waiter().waitUntilTableNotExists(request -> request.tableName(table.name()));
        table.createIfMissing();
    }
}
