package dev.liaskarllate.finmathly.calculation.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshot;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshots;
import dev.liaskarllate.finmathly.calculation.snapshot.SnapshotLayout;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

class SnapshotItemsTest {

    private final SnapshotLayout layout = new SnapshotLayout();

    @Test
    void anItemCarriesEveryFieldOfTheSnapshotInTheTypeOfItsValue() {
        Map<String, AttributeValue> item = SnapshotItems.itemOf(layout.fieldsOf(SecuritySnapshots.ntnB2031().build()));

        assertThat(item).hasSize(28)
                .containsEntry("securityId", AttributeValue.fromS("0192f4a1-7c3e-7b2a-9d41-5e8f2c6a1b03"))
                .containsEntry("version", AttributeValue.fromN("1"))
                .containsEntry("hasContractualRate", AttributeValue.fromBool(true))
                .containsEntry("faceValueAtIssue", AttributeValue.fromS("1000.00"))
                .containsEntry("issueDate", AttributeValue.fromS("2026-01-14"))
                .containsEntry("marketRateDayCountConvention", AttributeValue.fromNul(true));
    }

    @Test
    void theEventScheduleIsAListWithOneMapPerEvent() {
        Map<String, AttributeValue> item = SnapshotItems.itemOf(layout.fieldsOf(SecuritySnapshots.ntnB2031().build()));

        List<AttributeValue> events = item.get("events").l();

        assertThat(events).hasSize(10);
        assertThat(events.getFirst().m()).containsOnly(Map.entry("eventDate", AttributeValue.fromS("2026-05-15")),
                Map.entry("eventType", AttributeValue.fromS("INTEREST_PAYMENT")), Map.entry("amortizationFraction", AttributeValue.fromNul(true)));
    }

    @Test
    void theFieldsReadFromAnItemFormTheSameSnapshot() {
        SecuritySnapshot ntnB = SecuritySnapshots.ntnB2031().build();

        Map<String, Object> fields = SnapshotItems.fieldsOf(SnapshotItems.itemOf(layout.fieldsOf(ntnB)));

        assertThat(fields).containsEntry("version", 1L).containsEntry("amortizationBase", null);
        assertThat(layout.fromFields(fields, SecuritySnapshot.class)).isEqualTo(ntnB);
    }

    @Test
    void rejectsAValueThatNoFieldOfASnapshotHas() {
        assertThatThrownBy(() -> SnapshotItems.itemOf(Map.of("issueDate", LocalDate.of(2026, 1, 14))))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> SnapshotItems.fieldsOf(Map.of("codes", AttributeValue.fromSs(List.of("NTN-B")))))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> SnapshotItems.fieldsOf(Map.of("version", AttributeValue.fromN("1.5"))))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
