package dev.liaskarllate.finmathly.registry.audit;

import java.time.Clock;
import java.time.Duration;
import java.util.Optional;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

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

    /**
     * Names who makes each change: the user of the access token of the call,
     * or the system itself for a change that no call makes.
     */
    @Bean
    AuditorAware<String> auditorAware() {
        return () -> Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(JwtAuthenticationToken.class::isInstance)
                .map(Authentication::getName)
                .or(() -> Optional.of(SYSTEM_USER));
    }
}
