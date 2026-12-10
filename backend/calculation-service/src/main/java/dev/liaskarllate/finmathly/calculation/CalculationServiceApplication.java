package dev.liaskarllate.finmathly.calculation;

import java.time.Clock;
import java.time.Duration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CalculationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CalculationServiceApplication.class, args);
    }

    // The time of a calculation comes from one clock, which a test replaces.
    @Bean
    Clock clock() {
        return tickingInMicroseconds(Clock.systemUTC());
    }

    // Every time of the API has the microseconds of the times that the
    // registry service stores.
    static Clock tickingInMicroseconds(Clock clock) {
        return Clock.tick(clock, Duration.ofNanos(1_000));
    }
}
