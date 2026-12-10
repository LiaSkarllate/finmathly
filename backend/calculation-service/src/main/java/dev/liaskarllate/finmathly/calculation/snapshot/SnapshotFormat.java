package dev.liaskarllate.finmathly.calculation.snapshot;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.stereotype.Component;

import dev.liaskarllate.finmathly.calculation.daycount.DayCountConvention;
import dev.liaskarllate.finmathly.calculation.index.IndexValue;
import dev.liaskarllate.finmathly.calculation.json.DecimalJson;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshot;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

/**
 * The format of the two snapshots, the contract that the two services share
 * (README 4.5.2): each field under its name, a decimal and a date as a text,
 * and a field that does not apply as null. A field that this service does
 * not know is ignored, so that a newer registry service can add one. A
 * snapshot without a field that every security or index value has is
 * rejected, as a text that is not a snapshot.
 */
@Component
public class SnapshotFormat {

    private static final TypeReference<Map<String, Object>> FIELDS = new TypeReference<>() {
    };
    private static final String SECURITY_ID = "securityId";

    // A mapper of its own, so that a setting of the JSON of the API never changes the contract of the snapshots.
    private final JsonMapper json = JsonMapper.builder()
            .addModule(new SimpleModule()
                    .addSerializer(BigDecimal.class, new DecimalJson.Writer())
                    .addDeserializer(BigDecimal.class, new DecimalJson.Reader())
                    .addDeserializer(DayCountConvention.class, new DayCountConventionReader()))
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    /**
     * Tells which of the two kinds a snapshot in JSON is. A security snapshot
     * is the only one that carries the id of a security, so an index value
     * snapshot must never gain a field of that name. Rejects a text that is
     * not JSON, with an IllegalArgumentException.
     */
    public boolean isSecuritySnapshot(String snapshotJson) {
        try {
            return json.readTree(snapshotJson).has(SECURITY_ID);
        } catch (JacksonException malformed) {
            throw new IllegalArgumentException("The text is not a snapshot.", malformed);
        }
    }

    /** Reads a security snapshot from its JSON. Rejects a text that is not one, with an IllegalArgumentException. */
    public SecuritySnapshot readSecuritySnapshot(String snapshotJson) {
        return read(snapshotJson, SecuritySnapshot.class);
    }

    /** Reads an index value from its index value snapshot in JSON. Rejects a text that is not one, with an IllegalArgumentException. */
    public IndexValue readIndexValue(String snapshotJson) {
        return read(snapshotJson, IndexValue.class);
    }

    /**
     * Returns the fields of a snapshot under their names in the contract,
     * each as a text, a whole number, a boolean, a list, a map or null.
     */
    public Map<String, Object> fieldsOf(Object snapshot) {
        return json.convertValue(snapshot, FIELDS);
    }

    /** Returns the snapshot that the fields form. Rejects fields that form none, with an IllegalArgumentException. */
    public <T> T fromFields(Map<String, Object> fields, Class<T> snapshotType) {
        try {
            return json.convertValue(fields, snapshotType);
        } catch (JacksonException malformed) {
            throw notASnapshot("The fields are", snapshotType, malformed);
        }
    }

    private <T> T read(String snapshotJson, Class<T> snapshotType) {
        try {
            return json.readValue(snapshotJson, snapshotType);
        } catch (JacksonException malformed) {
            throw notASnapshot("The text is", snapshotType, malformed);
        }
    }

    // The reason names the field at fault and carries no value of the snapshot.
    private static IllegalArgumentException notASnapshot(String what, Class<?> snapshotType, JacksonException malformed) {
        return new IllegalArgumentException(what + " not a snapshot of the type " + snapshotType.getSimpleName() + ": "
                + malformed.getOriginalMessage() + " " + malformed.getPathReference(), malformed);
    }
}
