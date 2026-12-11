package dev.liaskarllate.finmathly.calculation.snapshot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import dev.liaskarllate.finmathly.calculation.daycount.DaysOverFixedBase;
import dev.liaskarllate.finmathly.calculation.index.IndexValue;
import dev.liaskarllate.finmathly.calculation.index.IndexValueType;
import dev.liaskarllate.finmathly.calculation.security.AmortizationBase;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshot;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshots;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

class SnapshotLayoutTest {

    private static final IndexValue IPCA_OF_APRIL_2026 = new IndexValue(SecuritySnapshots.IPCA, "IPCA", LocalDate.of(2026, 4, 1),
            IndexValueType.MONTHLY_INDEX_NUMBER, new BigDecimal("7596.09"), 1);

    private final SnapshotLayout layout = new SnapshotLayout();

    @Test
    void readsTheSecuritySnapshotOfTheReadme() {
        assertThat(layout.readSecuritySnapshot(SnapshotExamples.securitySnapshot())).isEqualTo(SecuritySnapshots.ntnB2031().build());
    }

    @Test
    void readsTheIndexValueSnapshotOfTheReadme() {
        assertThat(layout.readIndexValue(SnapshotExamples.indexValueSnapshot())).isEqualTo(IPCA_OF_APRIL_2026);
    }

    @Test
    void tellsASecuritySnapshotFromAnIndexValueSnapshotByTheIdOfTheSecurity() {
        assertThat(layout.isSecuritySnapshot(SnapshotExamples.securitySnapshot())).isTrue();
        assertThat(layout.isSecuritySnapshot(SnapshotExamples.indexValueSnapshot())).isFalse();
    }

    @Test
    void aTextThatIsNotJsonIsOfNeitherKind() {
        assertThatThrownBy(() -> layout.isSecuritySnapshot("not a snapshot")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aDecimalKeepsThePlacesItWasWrittenWith() {
        SecuritySnapshot snapshot = layout.readSecuritySnapshot(SnapshotExamples.securitySnapshot());

        assertThat(snapshot.faceValueAtIssue().toPlainString()).isEqualTo("1000.00");
        assertThat(snapshot.indexPercentage().toPlainString()).isEqualTo("1.00");
    }

    @Test
    void ignoresAFieldThatItDoesNotKnow() {
        String withANewField = SnapshotExamples.indexValueSnapshot().replace("\"version\": 1", "\"version\": 1, \"source\": \"IBGE\"");

        assertThat(layout.readIndexValue(withANewField)).isEqualTo(IPCA_OF_APRIL_2026);
    }

    @Test
    void readsADayCountConventionOfEitherTypeByItsName() {
        String withAFixedBase = SnapshotExamples.securitySnapshot().replace("\"BUSINESS_SEMIANNUAL\"", "\"BUSINESS_252\"");

        assertThat(layout.readSecuritySnapshot(withAFixedBase).contractualRateDayCountConvention()).isSameAs(DaysOverFixedBase.BUSINESS_252);
    }

    @Test
    void rejectsADecimalWrittenAsANumber() {
        String withANumber = SnapshotExamples.indexValueSnapshot().replace("\"7596.09\"", "7596.09");

        assertThatThrownBy(() -> layout.readIndexValue(withANumber)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsATextThatIsNotASnapshot() {
        assertThatThrownBy(() -> layout.readSecuritySnapshot("not a snapshot")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> layout.readIndexValue("{\"valueType\": \"WEEKLY_RATE\"}")).isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = { "securityId", "version", "code", "name", "modalityId", "modalityCode", "category", "hasContractualRate",
            "intermediateCutRule", "outputCutRule", "faceValueAtIssue", "issueDate", "compoundingStartDate", "maturityDate", "events" })
    void rejectsASecuritySnapshotWithoutAFieldThatEverySecurityHas(String field) {
        assertThatThrownBy(() -> layout.readSecuritySnapshot(without(field, SnapshotExamples.securitySnapshot())))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> layout.readSecuritySnapshot(withNullAs(field, SnapshotExamples.securitySnapshot())))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = { "eventDate", "eventType" })
    void rejectsASecuritySnapshotWithAnEventWithoutItsDateOrItsType(String field) {
        String withoutTheField = SnapshotExamples.securitySnapshot()
                .replace("{ \"eventDate\": \"2026-05-15\", \"eventType\": \"INTEREST_PAYMENT\",", "{ \"" + otherThan(field) + ",");

        assertThatThrownBy(() -> layout.readSecuritySnapshot(withoutTheField)).isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = { "indexId", "indexCode", "referenceDate", "valueType", "value", "version" })
    void rejectsAnIndexValueSnapshotWithoutOneOfItsFields(String field) {
        assertThatThrownBy(() -> layout.readIndexValue(without(field, SnapshotExamples.indexValueSnapshot())))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> layout.readIndexValue(withNullAs(field, SnapshotExamples.indexValueSnapshot())))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void theRejectionOfASnapshotNamesTheFieldThatItLacks() {
        assertThatThrownBy(() -> layout.readSecuritySnapshot(without("maturityDate", SnapshotExamples.securitySnapshot())))
                .hasMessageContaining("maturityDate");
        assertThatThrownBy(() -> layout.readIndexValue(without("value", SnapshotExamples.indexValueSnapshot())))
                .hasMessageContaining("value");
    }

    @Test
    void rejectsFieldsReadFromTheStorageThatLackOneThatEverySecurityHas() {
        Map<String, Object> fields = new java.util.HashMap<>(layout.fieldsOf(SecuritySnapshots.ntnB2031().build()));
        fields.remove("code");

        assertThatThrownBy(() -> layout.fromFields(fields, SecuritySnapshot.class)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @SuppressWarnings("unchecked")
    void givesTheFieldsOfASnapshotUnderTheNamesOfTheContract() {
        Map<String, Object> fields = layout.fieldsOf(SecuritySnapshots.ntnB2031().build());

        assertThat(fields).hasSize(28)
                .containsEntry("securityId", "0192f4a1-7c3e-7b2a-9d41-5e8f2c6a1b03")
                .containsEntry("version", 1)
                .containsEntry("hasContractualRate", true)
                .containsEntry("contractualRateDayCountConvention", "BUSINESS_SEMIANNUAL")
                .containsEntry("marketRateDayCountConvention", null)
                .containsEntry("inputDecimalPlaces", 8)
                .containsEntry("intermediateCutRule", "TRUNCATE")
                .containsEntry("faceValueAtIssue", "1000.00")
                .containsEntry("issueDate", "2026-01-14")
                .containsEntry("indexValueType", "MONTHLY_INDEX_NUMBER")
                .containsEntry("amortizationBase", null);
        List<Map<String, Object>> events = (List<Map<String, Object>>) fields.get("events");
        assertThat(events).hasSize(10);
        assertThat(events.getFirst()).containsOnlyKeys("eventDate", "eventType", "amortizationFraction")
                .containsEntry("eventDate", "2026-05-15")
                .containsEntry("eventType", "INTEREST_PAYMENT")
                .containsEntry("amortizationFraction", null);
    }

    @Test
    void givesTheFieldsOfAnIndexValueSnapshot() {
        assertThat(layout.fieldsOf(IPCA_OF_APRIL_2026)).containsOnly(Map.entry("indexId", "0192f4a0-3b1d-7e5c-8a27-4d6f9e1c2b84"),
                Map.entry("indexCode", "IPCA"), Map.entry("referenceDate", "2026-04-01"), Map.entry("valueType", "MONTHLY_INDEX_NUMBER"),
                Map.entry("value", "7596.09"), Map.entry("version", 1));
    }

    @Test
    void aSnapshotReadFromItsFieldsEqualsTheSnapshot() {
        SecuritySnapshot bond = SecuritySnapshots.fixedRateBond()
                .withAmortization(LocalDate.of(2026, 6, 30), "0.50", AmortizationBase.FACE_VALUE_AT_ISSUE)
                .build();

        assertThat(layout.fromFields(layout.fieldsOf(bond), SecuritySnapshot.class)).isEqualTo(bond);
        assertThat(layout.fromFields(layout.fieldsOf(IPCA_OF_APRIL_2026), IndexValue.class)).isEqualTo(IPCA_OF_APRIL_2026);
    }

    private static final JsonMapper PLAIN_JSON = JsonMapper.builder().build();
    private static final TypeReference<Map<String, Object>> FIELDS = new TypeReference<>() {
    };

    private static String without(String field, String snapshotJson) {
        Map<String, Object> fields = PLAIN_JSON.readValue(snapshotJson, FIELDS);
        assertThat(fields).containsKey(field);
        fields.remove(field);
        return PLAIN_JSON.writeValueAsString(fields);
    }

    private static String withNullAs(String field, String snapshotJson) {
        Map<String, Object> fields = PLAIN_JSON.readValue(snapshotJson, FIELDS);
        assertThat(fields).containsKey(field);
        fields.put(field, null);
        return PLAIN_JSON.writeValueAsString(fields);
    }

    // The first event of the example with one of its two fields that every event has, and not the other.
    private static String otherThan(String field) {
        return field.equals("eventDate") ? "eventType\": \"INTEREST_PAYMENT\"" : "eventDate\": \"2026-05-15\"";
    }
}
