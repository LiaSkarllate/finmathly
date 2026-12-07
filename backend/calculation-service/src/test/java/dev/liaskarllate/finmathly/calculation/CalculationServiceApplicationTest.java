package dev.liaskarllate.finmathly.calculation;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

class CalculationServiceApplicationTest {

    @Test
    void theClockOfTheServiceTicksInMicrosecondsAsEveryTimeOfTheApi() {
        Clock withNanoseconds = Clock.fixed(Instant.parse("2026-11-30T21:00:00.123456789Z"), ZoneOffset.UTC);

        assertThat(CalculationServiceApplication.tickingInMicroseconds(withNanoseconds).instant())
                .isEqualTo(Instant.parse("2026-11-30T21:00:00.123456Z"));
    }
}
