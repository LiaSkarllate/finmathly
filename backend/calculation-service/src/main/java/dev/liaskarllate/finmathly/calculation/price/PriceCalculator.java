package dev.liaskarllate.finmathly.calculation.price;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;

import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import dev.liaskarllate.finmathly.calculation.index.IndexFactorCalculators;
import dev.liaskarllate.finmathly.calculation.rejection.NotCalculableException;
import dev.liaskarllate.finmathly.calculation.schedule.PaymentSchedule;
import dev.liaskarllate.finmathly.calculation.schedule.SecurityFactors;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshot;

@Component
public final class PriceCalculator {

    private final IndexFactorCalculators calculators;

    public PriceCalculator(IndexFactorCalculators calculators) {
        this.calculators = calculators;
    }

    /**
     * Calculates the prices of one unit of the security on the calculation
     * date: its par unit price (PU par), when it has one, and, at a market
     * rate, its unit price (PU) with the payments it discounts.
     * Rejects, with the code of the security and the calculation date, a
     * calculation date outside the term of the security or, for a monthly
     * index number, not on a monthly anniversary, a market rate that the
     * security does not take, of -1 or less or with more decimal places than
     * the input limit, a request without a market rate for a security
     * without a par unit price, a needed index value that is not held, a
     * count of business days that needs a date outside the holiday calendar,
     * a value it divides by that is cut to zero, and a schedule that leaves
     * an invalid outstanding face value, debt or period factor.
     *
     * @param snapshot        the security, with its contractual rules and its events
     * @param calculationDate the date of the prices
     * @param marketRate      an effective annual rate as a decimal, or null to ask for the par unit price alone
     */
    public Price calculate(SecuritySnapshot snapshot, LocalDate calculationDate, @Nullable BigDecimal marketRate) {
        try {
            PriceRequestRules.check(snapshot, calculationDate, marketRate);
            return priceOf(snapshot, calculationDate, marketRate);
        } catch (NotCalculableException rejection) {
            throw rejection.with(Map.of("securityCode", snapshot.code(), "calculationDate", calculationDate));
        }
    }

    private Price priceOf(SecuritySnapshot snapshot, LocalDate calculationDate, @Nullable BigDecimal marketRate) {
        SecurityFactors factors = new SecurityFactors(snapshot, calculators);
        PaymentSchedule schedule = new PaymentSchedule(snapshot, factors);
        ParUnitPriceComponents components = snapshot.hasParUnitPrice()
                ? ParUnitPriceComponents.on(calculationDate, snapshot, factors, schedule)
                : null;
        BigDecimal parUnitPrice = components == null ? null : components.parUnitPrice(snapshot);
        if (marketRate == null) {
            return new Price(null, parUnitPrice, null, List.of(), components);
        }

        List<Payment> paymentSchedule = discounted(schedule.paymentsAfter(calculationDate), marketRate, snapshot, calculationDate);
        BigDecimal unitPrice = snapshot.cutByOutputRule(presentValue(paymentSchedule));
        BigDecimal reference = parUnitPrice == null ? snapshot.faceValueAtIssue() : parUnitPrice;

        return new Price(unitPrice, parUnitPrice, PriceReading.of(unitPrice, reference), paymentSchedule, components);
    }

    private static List<Payment> discounted(SortedMap<LocalDate, BigDecimal> payments, BigDecimal marketRate, SecuritySnapshot snapshot,
            LocalDate calculationDate) {
        return payments.entrySet().stream()
                .map(payment -> Payment.discounted(payment.getKey(), payment.getValue(), marketRate, snapshot.marketRateDayCountConvention(),
                        calculationDate, snapshot.intermediateCut()))
                .toList();
    }

    // One sum for a security of one payment or of many, each present value already cut.
    private static BigDecimal presentValue(List<Payment> paymentSchedule) {
        return paymentSchedule.stream()
                .map(Payment::presentValue)
                .reduce(BigDecimal.ZERO, (total, presentValue) -> total.add(presentValue, MathContext.DECIMAL128));
    }
}
