package dev.liaskarllate.finmathly.calculation.snapshot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.calculation.daycount.DaysOverFixedBase;
import dev.liaskarllate.finmathly.calculation.index.IndexValue;
import dev.liaskarllate.finmathly.calculation.index.IndexValueType;
import dev.liaskarllate.finmathly.calculation.security.AmortizationBase;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshot;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshots;

class SnapshotFormatTest {

    private static final IndexValue IPCA_OF_APRIL_2026 = new IndexValue(SecuritySnapshots.IPCA, "IPCA", LocalDate.of(2026, 4, 1),
            IndexValueType.MONTHLY_INDEX_NUMBER, new BigDecimal("7596.09"), 1);

    private final SnapshotFormat format = new SnapshotFormat();

    // The two examples of README 4.5.2, copied as they are.
    private static String example(String name) {
        try (InputStream example = SnapshotFormatTest.class.getResourceAsStream("/snapshots/" + name)) {
            return new String(example.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException unreadable) {
            throw new UncheckedIOException(unreadable);
        }
    }

    @Test
    void readsTheSecuritySnapshotOfTheReadme() {
        assertThat(format.readSecuritySnapshot(example("security-snapshot.json"))).isEqualTo(SecuritySnapshots.ntnB2031().build());
    }

    @Test
    void readsTheIndexValueSnapshotOfTheReadme() {
        assertThat(format.readIndexValue(example("index-value-snapshot.json"))).isEqualTo(IPCA_OF_APRIL_2026);
    }

    @Test
    void aDecimalKeepsThePlacesItWasWrittenWith() {
        SecuritySnapshot snapshot = format.readSecuritySnapshot(example("security-snapshot.json"));

        assertThat(snapshot.faceValueAtIssue().toPlainString()).isEqualTo("1000.00");
        assertThat(snapshot.indexPercentage().toPlainString()).isEqualTo("1.00");
    }

    @Test
    void ignoresAFieldThatItDoesNotKnow() {
        String withANewField = example("index-value-snapshot.json").replace("\"version\": 1", "\"version\": 1, \"source\": \"IBGE\"");

        assertThat(format.readIndexValue(withANewField)).isEqualTo(IPCA_OF_APRIL_2026);
    }

    @Test
    void readsADayCountConventionOfEitherTypeByItsName() {
        String withAFixedBase = example("security-snapshot.json").replace("\"BUSINESS_SEMIANNUAL\"", "\"BUSINESS_252\"");

        assertThat(format.readSecuritySnapshot(withAFixedBase).contractualRateDayCountConvention()).isSameAs(DaysOverFixedBase.BUSINESS_252);
    }

    @Test
    void rejectsADecimalWrittenAsANumber() {
        String withANumber = example("index-value-snapshot.json").replace("\"7596.09\"", "7596.09");

        assertThatThrownBy(() -> format.readIndexValue(withANumber)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsATextThatIsNotASnapshot() {
        assertThatThrownBy(() -> format.readSecuritySnapshot("not a snapshot")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> format.readIndexValue("{\"valueType\": \"WEEKLY_RATE\"}")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @SuppressWarnings("unchecked")
    void givesTheFieldsOfASnapshotUnderTheNamesOfTheContract() {
        Map<String, Object> fields = format.fieldsOf(SecuritySnapshots.ntnB2031().build());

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
        assertThat(format.fieldsOf(IPCA_OF_APRIL_2026)).containsOnly(Map.entry("indexId", "0192f4a0-3b1d-7e5c-8a27-4d6f9e1c2b84"),
                Map.entry("indexCode", "IPCA"), Map.entry("referenceDate", "2026-04-01"), Map.entry("valueType", "MONTHLY_INDEX_NUMBER"),
                Map.entry("value", "7596.09"), Map.entry("version", 1));
    }

    @Test
    void aSnapshotReadFromItsFieldsEqualsTheSnapshot() {
        SecuritySnapshot bond = SecuritySnapshots.fixedRateBond()
                .withAmortization(LocalDate.of(2026, 6, 30), "0.50", AmortizationBase.FACE_VALUE_AT_ISSUE)
                .build();

        assertThat(format.fromFields(format.fieldsOf(bond), SecuritySnapshot.class)).isEqualTo(bond);
        assertThat(format.fromFields(format.fieldsOf(IPCA_OF_APRIL_2026), IndexValue.class)).isEqualTo(IPCA_OF_APRIL_2026);
    }
}
