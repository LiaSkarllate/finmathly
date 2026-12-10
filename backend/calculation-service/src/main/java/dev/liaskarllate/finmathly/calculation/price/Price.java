package dev.liaskarllate.finmathly.calculation.price;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.lang.Nullable;

/**
 * The prices of one unit of a security on a calculation date, each cut by
 * the output cut rule.
 *
 * @param unitPrice              the unit price (PU), null without a market rate
 * @param parUnitPrice           the par unit price (PU par), null for a security that has none
 * @param reading                how the unit price reads against the par unit price, or against the face value at
 *                               issue (VNE) when the security has no par unit price, null without a unit price
 * @param paymentSchedule        the payments after the calculation date, in date order, empty without a market rate
 * @param parUnitPriceComponents the values from which the par unit price is built, null without one
 */
public record Price(@Nullable BigDecimal unitPrice, @Nullable BigDecimal parUnitPrice, @Nullable PriceReading reading,
        List<Payment> paymentSchedule, @Nullable ParUnitPriceComponents parUnitPriceComponents) {

    public Price {
        paymentSchedule = List.copyOf(paymentSchedule);
    }
}
