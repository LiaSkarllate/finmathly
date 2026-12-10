package dev.liaskarllate.finmathly.calculation.price;

import java.math.BigDecimal;

/** How a unit price (PU) reads against the value it is compared with. */
public enum PriceReading {
    AT_PAR,
    PREMIUM,
    DISCOUNT;

    /**
     * Reads a unit price (PU) against its reference: the par unit price (PU
     * par) of the security, or its face value at issue (VNE) when it has no
     * par unit price.
     */
    public static PriceReading of(BigDecimal unitPrice, BigDecimal reference) {
        int difference = unitPrice.compareTo(reference);
        if (difference == 0) {
            return AT_PAR;
        }
        return difference > 0 ? PREMIUM : DISCOUNT;
    }
}
