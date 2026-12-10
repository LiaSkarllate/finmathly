package dev.liaskarllate.finmathly.calculation.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

/** Gives each of the two tables of README 4.5.1 as the environment of the service holds it. */
@Component
class SnapshotTables {

    private final DynamoDbClient dynamoDb;
    private final String namePrefix;
    private final boolean createTables;

    /**
     * @param namePrefix   what comes before the name of each table, so that one DynamoDB can hold the tables of the
     *                     service and those of its tests
     * @param createTables whether the service creates its tables, as it does where no one else creates them
     */
    SnapshotTables(DynamoDbClient dynamoDb, @Value("${finmathly.dynamodb.table-name-prefix}") String namePrefix,
            @Value("${finmathly.dynamodb.create-tables}") boolean createTables) {
        this.dynamoDb = dynamoDb;
        this.namePrefix = namePrefix;
        this.createTables = createTables;
    }

    /**
     * Returns a table, created first when it does not exist and the service
     * is set to create its tables.
     *
     * @param sortKey null for a table whose key is its partition key alone
     */
    SnapshotTable table(String name, String partitionKey, @Nullable String sortKey) {
        SnapshotTable table = new SnapshotTable(dynamoDb, namePrefix + name, partitionKey, sortKey);
        if (createTables) {
            table.createIfMissing();
        }
        return table;
    }
}
