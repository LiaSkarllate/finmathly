package dev.liaskarllate.finmathly.calculation.price;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.calculation.cut.CutRule;
import dev.liaskarllate.finmathly.calculation.cut.IntermediateCut;
import dev.liaskarllate.finmathly.calculation.daycount.DaysOverFixedBase;
import dev.liaskarllate.finmathly.calculation.rejection.NotCalculableException;

class PaymentTest {

    private static final LocalDate CALCULATION_DATE = LocalDate.of(2026, 11, 30);
    private static final IntermediateCut TRUNCATED_AT_14 = new IntermediateCut(CutRule.TRUNCATE, 14, "NTN-F");
    private static final BigDecimal COUPON = new BigDecimal("48.80884817015000");

    @Test
    void discountsAPaymentAtTheMarketRateOverTheDaysOfItsConvention() {
        Payment coupon = Payment.discounted(LocalDate.of(2027, 1, 1), COUPON, new BigDecimal("0.1425"), DaysOverFixedBase.BUSINESS_252,
                CALCULATION_DATE, TRUNCATED_AT_14);

        assertThat(coupon).isEqualTo(new Payment(LocalDate.of(2027, 1, 1), 23, COUPON, new BigDecimal("48.21898140694981")));
    }

    @Test
    void aPaymentWithNoDayLeftIsWorthItsOwnValue() {
        Payment faceValue = Payment.discounted(LocalDate.of(2029, 1, 1), new BigDecimal("1000.00"), new BigDecimal("0.1325"),
                DaysOverFixedBase.BUSINESS_252, LocalDate.of(2028, 12, 30), TRUNCATED_AT_14);

        assertThat(faceValue.days()).isZero();
        assertThat(faceValue.presentValue().toPlainString()).isEqualTo("1000.00000000000000");
    }

    @Test
    void aNegativeMarketRateRaisesThePresentValue() {
        Payment payment = Payment.discounted(LocalDate.of(2026, 12, 27), new BigDecimal("1210.00000000000000"), new BigDecimal("-0.05"),
                DaysOverFixedBase.ACTUAL_360, LocalDate.of(2026, 1, 1), TRUNCATED_AT_14);

        assertThat(payment.days()).isEqualTo(360);
        assertThat(payment.presentValue().toPlainString()).isEqualTo("1273.68421052631578");
    }

    @Test
    void rejectsADiscountThatTheIntermediateCutRuleCutsToZero() {
        IntermediateCut truncatedAtNoPlace = new IntermediateCut(CutRule.TRUNCATE, 0, "BOND");

        assertThatThrownBy(() -> Payment.discounted(LocalDate.of(2026, 12, 27), new BigDecimal("1000"), new BigDecimal("-0.5"),
                DaysOverFixedBase.ACTUAL_360, LocalDate.of(2026, 1, 1), truncatedAtNoPlace))
                .isInstanceOfSatisfying(NotCalculableException.class,
                        rejection -> assertThat(rejection.getType()).isEqualTo("divisor-cut-to-zero"));
    }
}
