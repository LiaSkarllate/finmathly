package dev.liaskarllate.finmathly.registry.audit;

import java.time.Clock;
import java.time.Duration;
import java.util.Optional;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing(dateTimeProviderRef = "auditDateTimeProvider")
class AuditingConfiguration {

    static final String SYSTEM_USER = "system";

    @Bean
    Clock clock() {
        return tickingInMicroseconds(Clock.systemUTC());
    }

    // PostgreSQL keeps a time with microseconds. A finer instant would
    // differ from the one read back.
    static Clock tickingInMicroseconds(Clock clock) {
        return Clock.tick(clock, Duration.ofNanos(1_000));
    }

    @Bean
    DateTimeProvider auditDateTimeProvider(Clock clock) {
        return () -> Optional.of(clock.instant());
    }

    @Bean
    AuditorAware<String> auditorAware() {
        return () -> Optional.of(SYSTEM_USER);
    }
}
