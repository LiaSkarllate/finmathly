package dev.liaskarllate.finmathly.calculation.price;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import org.springframework.lang.Nullable;

import dev.liaskarllate.finmathly.calculation.daycount.DaysOverFixedBase;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshot;

/**
 * The answer to a request for the prices of a security: the prices, what was
 * asked, and the version of the security that the calculation used.
 *
 * @param security   the snapshot that the calculation used
 * @param marketRate null in a request for the par unit price (PU par) alone
 */
public record PriceResult(SecuritySnapshot security, LocalDate calculationDate, @Nullable BigDecimal marketRate, Price price,
        Instant calculatedAt) {

    /**
     * Returns the day count convention of the market rate that counted the
     * days of the payment schedule, null without a unit price (PU).
     */
    @Nullable
    public DaysOverFixedBase marketRateDayCountConvention() {
        return price.unitPrice() == null ? null : security.marketRateDayCountConvention();
    }
}
