package dev.liaskarllate.finmathly.registry.audit;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

class AuditingConfigurationTest {

    @Test
    void theClockOfTheServiceTicksInMicrosecondsAsTheDatabaseKeepsThem() {
        Clock withNanoseconds = Clock.fixed(Instant.parse("2026-03-02T12:00:00.123456789Z"), ZoneOffset.UTC);

        assertThat(AuditingConfiguration.tickingInMicroseconds(withNanoseconds).instant())
                .isEqualTo(Instant.parse("2026-03-02T12:00:00.123456Z"));
    }
}
