package dev.liaskarllate.finmathly.registry.security;

import static dev.liaskarllate.finmathly.registry.modality.EventType.AMORTIZATION;
import static dev.liaskarllate.finmathly.registry.modality.EventType.INTEREST_PAYMENT;
import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class SecurityTest {

    private final Security debenture = new Security(Securities.diDebenture2029().build());

    private List<Event> events() {
        return debenture.getAttributes().eventSchedule().events();
    }

    private Event amortization() {
        return events().stream().filter(event -> event.getEventType() == AMORTIZATION).findFirst().orElseThrow();
    }

    private static SecurityDraft withAmortizationOf(String amortizationFraction) {
        return Securities.diDebenture2029().withoutEventOn("2028-01-15")
                .withEvent("2028-01-15", INTEREST_PAYMENT, null)
                .withEvent("2028-01-15", AMORTIZATION, amortizationFraction);
    }

    @Test
    void aChangeReplacesTheContractAndLeavesTheSameEventScheduleAsItWas() {
        List<Event> scheduled = events();

        boolean scheduleChanged = debenture.replace(Securities.diDebenture2029().with(draft -> {
            draft.name = "Debenture DI + 3% January 2029";
            draft.contractualRate = new BigDecimal("0.03");
        }).build());

        assertThat(scheduleChanged).isFalse();
        assertThat(debenture.getAttributes().name()).isEqualTo("Debenture DI + 3% January 2029");
        assertThat(debenture.getAttributes().contractualRate()).isEqualTo(new BigDecimal("0.03"));
        assertThat(events()).containsExactlyElementsOf(scheduled);
    }

    @Test
    void anEventThatTheNewScheduleKeepsStaysTheRowThatItWas() {
        List<Event> scheduled = events();
        Event removed = scheduled.getLast();

        boolean scheduleChanged = debenture.replace(Securities.diDebenture2029().withoutEventOn("2028-07-15")
                .withEvent("2028-10-15", INTEREST_PAYMENT, null).build());

        assertThat(scheduleChanged).isTrue();
        assertThat(events()).hasSize(6).doesNotContain(removed)
                .containsAll(scheduled.subList(0, 5));
        assertThat(events().getLast().getEventDate()).isEqualTo(LocalDate.of(2028, 10, 15));
    }

    @Test
    void anEventRemovedAloneChangesTheSchedule() {
        assertThat(debenture.replace(Securities.diDebenture2029().withoutEventOn("2028-07-15").build())).isTrue();
        assertThat(events()).hasSize(5);
    }

    @Test
    void anotherAmortizationFractionChangesTheScheduleInTheSameRow() {
        Event amortization = amortization();

        boolean scheduleChanged = debenture.replace(withAmortizationOf("0.4").build());

        assertThat(scheduleChanged).isTrue();
        assertThat(amortization()).isSameAs(amortization);
        assertThat(amortization.getAmortizationFraction()).isEqualTo(new BigDecimal("0.4"));
    }

    @Test
    void aChangeOfDecimalPlacesAloneTakesThePlacesThatTheUserTyped() {
        boolean scheduleChanged = debenture.replace(withAmortizationOf("0.50").with(draft -> {
            draft.faceValueAtIssue = new BigDecimal("1000.0");
            draft.contractualRate = new BigDecimal("0.020");
            draft.indexPercentage = new BigDecimal("1");
        }).build());

        assertThat(scheduleChanged).isTrue();
        assertThat(amortization().getAmortizationFraction()).isEqualTo(new BigDecimal("0.50"));
        assertThat(debenture.getAttributes().faceValueAtIssue()).isEqualTo(new BigDecimal("1000.0"));
        assertThat(debenture.getAttributes().contractualRate()).isEqualTo(new BigDecimal("0.020"));
        assertThat(debenture.getAttributes().indexPercentage()).isEqualTo(new BigDecimal("1"));
    }
}
