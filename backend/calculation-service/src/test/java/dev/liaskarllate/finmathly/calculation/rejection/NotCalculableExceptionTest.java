package dev.liaskarllate.finmathly.calculation.rejection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

class NotCalculableExceptionTest {

    @Test
    void aRejectionGainsFieldsFromALayerThatKnowsMore() {
        NotCalculableException rejection = new NotCalculableException("index-value-missing", "No value.",
                Map.of("date", LocalDate.of(2026, 3, 15), "latestUsableDate", LocalDate.of(2026, 2, 15)));
        Map<String, Object> more = new HashMap<>();
        more.put("indexCode", "IPCA");
        more.put("latestUsableDate", null);

        NotCalculableException named = rejection.with(more);

        assertThat(named.getType()).isEqualTo("index-value-missing");
        assertThat(named.getMessage()).isEqualTo("No value.");
        assertThat(named.getFields()).containsOnly(entry("date", LocalDate.of(2026, 3, 15)), entry("indexCode", "IPCA"),
                entry("latestUsableDate", null));
        assertThat(rejection.getFields()).doesNotContainKey("indexCode");
    }
}
