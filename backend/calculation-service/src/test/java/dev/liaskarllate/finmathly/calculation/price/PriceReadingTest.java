package dev.liaskarllate.finmathly.calculation.price;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class PriceReadingTest {

    @Test
    void aUnitPriceEqualToItsReferenceIsAtParWhateverTheirDecimalPlaces() {
        assertThat(PriceReading.of(new BigDecimal("1000.000000"), new BigDecimal("1000.00"))).isEqualTo(PriceReading.AT_PAR);
    }

    @Test
    void aHigherUnitPriceIsAtAPremiumAndALowerOneAtADiscount() {
        assertThat(PriceReading.of(new BigDecimal("1000.000001"), new BigDecimal("1000.000000"))).isEqualTo(PriceReading.PREMIUM);
        assertThat(PriceReading.of(new BigDecimal("999.999999"), new BigDecimal("1000.000000"))).isEqualTo(PriceReading.DISCOUNT);
    }
}
