package dev.liaskarllate.finmathly.calculation.storage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.lang.Nullable;

import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

/**
 * Turns the fields of a snapshot into the attributes of an item, and back.
 * An item carries every field of its snapshot under the same name, in the
 * type of its value: a text, a whole number, a boolean, a null, a list or
 * a map.
 */
final class SnapshotItems {

    private SnapshotItems() {
    }

    static Map<String, AttributeValue> itemOf(Map<String, Object> fields) {
        Map<String, AttributeValue> item = new HashMap<>();
        fields.forEach((name, value) -> item.put(name, attributeOf(value)));
        return item;
    }

    static Map<String, Object> fieldsOf(Map<String, AttributeValue> item) {
        Map<String, Object> fields = new HashMap<>();
        item.forEach((name, attribute) -> fields.put(name, valueOf(attribute)));
        return fields;
    }

    private static AttributeValue attributeOf(@Nullable Object value) {
        return switch (value) {
            case null -> AttributeValue.fromNul(true);
            case String text -> AttributeValue.fromS(text);
            case Boolean flag -> AttributeValue.fromBool(flag);
            case Number number -> AttributeValue.fromN(number.toString());
            case List<?> list -> AttributeValue.fromL(list.stream().map(SnapshotItems::attributeOf).toList());
            case Map<?, ?> map -> AttributeValue.fromM(itemOf(namedFields(map)));
            default -> throw new IllegalArgumentException("No field of a snapshot holds a value of the type " + value.getClass().getName() + ".");
        };
    }

    @Nullable
    private static Object valueOf(AttributeValue attribute) {
        return switch (attribute.type()) {
            case NUL -> null;
            case S -> attribute.s();
            case BOOL -> attribute.bool();
            case N -> Long.valueOf(attribute.n());
            case L -> attribute.l().stream().map(SnapshotItems::valueOf).toList();
            case M -> fieldsOf(attribute.m());
            default -> throw new IllegalArgumentException("No field of a snapshot is stored as an attribute of the type " + attribute.type() + ".");
        };
    }

    private static Map<String, Object> namedFields(Map<?, ?> map) {
        Map<String, Object> fields = new HashMap<>();
        map.forEach((name, value) -> fields.put((String) name, value));
        return fields;
    }
}
