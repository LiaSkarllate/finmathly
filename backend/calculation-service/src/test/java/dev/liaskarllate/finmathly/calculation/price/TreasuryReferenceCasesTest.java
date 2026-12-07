package dev.liaskarllate.finmathly.calculation.price;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.calculation.index.InMemoryIndexValueReader;
import dev.liaskarllate.finmathly.calculation.index.IndexFactorCalculators;
import dev.liaskarllate.finmathly.calculation.index.IndexValueType;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshots;

// The rates, the business days and the prices come from the examples of the
// calculation methodology of the Treasury that README 2.5.3 cites, both
// settled on 21 May 2008.
class TreasuryReferenceCasesTest {

    private static final LocalDate SETTLEMENT_DATE = LocalDate.of(2008, 5, 21);

    private final PriceCalculator calculator = new PriceCalculator(IndexFactorCalculators
            .readingFrom(new InMemoryIndexValueReader(SecuritySnapshots.IPCA, IndexValueType.MONTHLY_INDEX_NUMBER)));

    @Test
    void theLtnOfTheTreasuryMethodologyHasItsPublishedUnitPrice() {
        Price price = calculator.calculate(SecuritySnapshots.treasuryLtn2010().build(), SETTLEMENT_DATE, new BigDecimal("0.1436"));

        assertThat(price.paymentSchedule()).extracting(Payment::days).containsExactly(532L);
        assertThat(price.unitPrice().toPlainString()).isEqualTo("753.315323");
    }

    @Test
    void theNtnFOfTheTreasuryMethodologyCountsThePublishedBusinessDays() {
        Price price = calculator.calculate(SecuritySnapshots.treasuryNtnF2014().build(), SETTLEMENT_DATE, new BigDecimal("0.1366"));

        assertThat(price.paymentSchedule()).extracting(Payment::days)
                .containsExactly(28L, 159L, 281L, 409L, 532L, 660L, 784L, 911L, 1036L, 1162L, 1285L, 1415L);
    }

    // The Treasury rounds the coupon at five places and each discounted
    // payment at nine, and finmathly has one cut rule for every intermediate
    // value, so the two prices part in the last places (README 2.5.3).
    @Test
    void theNtnFOfTheTreasuryMethodologyPartsFromItsPublishedUnitPriceOnlyInTheLastPlaces() {
        BigDecimal publishedUnitPrice = new BigDecimal("903.075616");

        Price price = calculator.calculate(SecuritySnapshots.treasuryNtnF2014().build(), SETTLEMENT_DATE, new BigDecimal("0.1366"));

        assertThat(price.unitPrice().toPlainString()).isEqualTo("903.075600");
        assertThat(price.unitPrice().subtract(publishedUnitPrice).abs()).isLessThan(new BigDecimal("0.0001"));
        assertThat(price.parUnitPrice().toPlainString()).isEqualTo("1037.492533");
    }
}
