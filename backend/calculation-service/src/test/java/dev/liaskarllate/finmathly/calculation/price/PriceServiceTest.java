package dev.liaskarllate.finmathly.calculation.price;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.calculation.daycount.DaysOverFixedBase;
import dev.liaskarllate.finmathly.calculation.index.InMemoryIndexValueReader;
import dev.liaskarllate.finmathly.calculation.index.IndexFactorCalculators;
import dev.liaskarllate.finmathly.calculation.index.IndexValueType;
import dev.liaskarllate.finmathly.calculation.security.InMemorySecuritySnapshotReader;
import dev.liaskarllate.finmathly.calculation.security.SecurityNotFoundException;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshot;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshots;

class PriceServiceTest {

    private static final LocalDate CALCULATION_DATE = LocalDate.of(2026, 11, 30);
    private static final BigDecimal MARKET_RATE = new BigDecimal("0.1425");
    private static final Instant NOW = Instant.parse("2026-11-30T21:00:00Z");

    private final SecuritySnapshot ntnF = SecuritySnapshots.ntnF2035().build();
    private final PriceService prices = new PriceService(InMemorySecuritySnapshotReader.holding(ntnF),
            new PriceCalculator(IndexFactorCalculators.readingFrom(new InMemoryIndexValueReader(SecuritySnapshots.IPCA, IndexValueType.MONTHLY_INDEX_NUMBER))),
            Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void calculatesThePricesOfTheLatestSnapshotOfTheSecurity() {
        PriceResult result = prices.calculate(ntnF.securityId(), CALCULATION_DATE, MARKET_RATE);

        assertThat(result.security()).isEqualTo(ntnF);
        assertThat(result.calculationDate()).isEqualTo(CALCULATION_DATE);
        assertThat(result.marketRate()).isEqualTo(MARKET_RATE);
        assertThat(result.price().unitPrice().toPlainString()).isEqualTo("851.505947");
        assertThat(result.price().parUnitPrice().toPlainString()).isEqualTo("1039.796104");
        assertThat(result.calculatedAt()).isEqualTo(NOW);
    }

    @Test
    void aResultWithAUnitPriceCarriesTheConventionThatCountedTheDaysOfItsPayments() {
        assertThat(prices.calculate(ntnF.securityId(), CALCULATION_DATE, MARKET_RATE).marketRateDayCountConvention())
                .isEqualTo(DaysOverFixedBase.BUSINESS_252);
    }

    @Test
    void aResultWithoutAUnitPriceCarriesNoConventionOfTheMarketRate() {
        PriceResult result = prices.calculate(ntnF.securityId(), CALCULATION_DATE, null);

        assertThat(result.price().unitPrice()).isNull();
        assertThat(result.marketRateDayCountConvention()).isNull();
    }

    @Test
    void rejectsASecurityWhoseSnapshotNeverArrived() {
        UUID unknown = UUID.randomUUID();

        assertThatThrownBy(() -> prices.calculate(unknown, CALCULATION_DATE, MARKET_RATE))
                .isInstanceOf(SecurityNotFoundException.class)
                .hasMessageContaining(unknown.toString());
    }
}
