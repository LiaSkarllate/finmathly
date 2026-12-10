package dev.liaskarllate.finmathly.calculation.storage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.springframework.lang.Nullable;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.BillingMode;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.GetItemResponse;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.QueryRequest;
import software.amazon.awssdk.services.dynamodb.model.ResourceInUseException;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;

/** A table that holds the latest snapshot under each key, every key a text. */
final class SnapshotTable {

    private static final String VERSION = "version";

    private final DynamoDbClient dynamoDb;
    private final String name;
    private final String partitionKey;
    @Nullable
    private final String sortKey;

    SnapshotTable(DynamoDbClient dynamoDb, String name, String partitionKey, @Nullable String sortKey) {
        this.dynamoDb = dynamoDb;
        this.name = name;
        this.partitionKey = partitionKey;
        this.sortKey = sortKey;
    }

    String name() {
        return name;
    }

    /** Creates the table, and waits until it takes items, unless it already exists. */
    void createIfMissing() {
        List<KeySchemaElement> key = new ArrayList<>();
        List<AttributeDefinition> keyAttributes = new ArrayList<>();
        key.add(KeySchemaElement.builder().attributeName(partitionKey).keyType(KeyType.HASH).build());
        keyAttributes.add(AttributeDefinition.builder().attributeName(partitionKey).attributeType(ScalarAttributeType.S).build());
        if (sortKey != null) {
            key.add(KeySchemaElement.builder().attributeName(sortKey).keyType(KeyType.RANGE).build());
            keyAttributes.add(AttributeDefinition.builder().attributeName(sortKey).attributeType(ScalarAttributeType.S).build());
        }
        try {
            dynamoDb.createTable(table -> table.tableName(name).keySchema(key).attributeDefinitions(keyAttributes)
                    .billingMode(BillingMode.PAY_PER_REQUEST));
        } catch (ResourceInUseException alreadyThere) {
            return;
        }
        dynamoDb.waiter().waitUntilTableExists(table -> table.tableName(name));
    }

    /**
     * Puts the item only if none is stored under its key or the stored one
     * has a lower version, in one atomic operation. An item that fails that
     * condition is discarded, and that is no error.
     */
    void putIfNewer(Map<String, AttributeValue> item) {
        try {
            // The queue delivers each message at least once and without ordering.
            // Only write if the version is higher, so a newer snapshot is never overwritten.
            dynamoDb.putItem(put -> put.tableName(name).item(item)
                    .conditionExpression("attribute_not_exists(#key) OR #version < :version")
                    .expressionAttributeNames(Map.of("#key", partitionKey, "#version", VERSION))
                    .expressionAttributeValues(Map.of(":version", item.get(VERSION))));
        } catch (ConditionalCheckFailedException olderOrRepeated) {
            // The stored snapshot is as new as this one, or newer.
        }
    }

    Optional<Map<String, AttributeValue>> find(Map<String, AttributeValue> key) {
        GetItemResponse stored = dynamoDb.getItem(get -> get.tableName(name).key(key));
        return stored.hasItem() ? Optional.of(stored.item()) : Optional.empty();
    }

    Stream<Map<String, AttributeValue>> scan() {
        return dynamoDb.scanPaginator(scan -> scan.tableName(name)).items().stream();
    }

    /** Reads the items that the query asks for, page by page and only as far as the stream is read. */
    Stream<Map<String, AttributeValue>> query(Consumer<QueryRequest.Builder> query) {
        return dynamoDb.queryPaginator(query.andThen(request -> request.tableName(name))).items().stream();
    }
}
