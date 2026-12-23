package dev.liaskarllate.finmathly.calculation.price;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import dev.liaskarllate.finmathly.calculation.security.SecurityNotFoundException;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshot;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshotReader;

@Service
public class PriceService {

    private final SecuritySnapshotReader securitySnapshots;
    private final PriceCalculator calculator;
    private final Clock clock;

    public PriceService(SecuritySnapshotReader securitySnapshots, PriceCalculator calculator, Clock clock) {
        this.securitySnapshots = securitySnapshots;
        this.calculator = calculator;
        this.clock = clock;
    }

    /**
     * Calculates the prices of a security on a date, from the latest snapshot
     * held of it. Nothing is stored: each call calculates again.
     *
     * @param marketRate null to ask for the par unit price (PU par) alone
     * @throws SecurityNotFoundException when no snapshot of the security has arrived
     * @throws dev.liaskarllate.finmathly.calculation.rejection.NotCalculableException for a reason of README 4.6.5
     */
    public PriceResult calculate(UUID securityId, LocalDate calculationDate, @Nullable BigDecimal marketRate) {
        SecuritySnapshot security = securitySnapshots.find(securityId).orElseThrow(() -> new SecurityNotFoundException(securityId));

        return new PriceResult(security, calculationDate, marketRate, calculator.calculate(security, calculationDate, marketRate),
                clock.instant());
    }
}
