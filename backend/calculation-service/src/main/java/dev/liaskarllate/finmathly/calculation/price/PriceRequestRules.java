package dev.liaskarllate.finmathly.calculation.price;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.springframework.lang.Nullable;

import dev.liaskarllate.finmathly.calculation.index.IndexValueType;
import dev.liaskarllate.finmathly.calculation.index.MonthlyAnniversaries;
import dev.liaskarllate.finmathly.calculation.rejection.NotCalculableException;
import dev.liaskarllate.finmathly.calculation.security.Category;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshot;

/**
 * The rules of README 4.6.5 that a request for a price is checked against
 * before anything is calculated: those of the calculation date first, then
 * those of the market rate.
 */
final class PriceRequestRules {

    private PriceRequestRules() {
    }

    static void check(SecuritySnapshot snapshot, LocalDate calculationDate, @Nullable BigDecimal marketRate) {
        requireADateInsideTheTerm(snapshot, calculationDate);
        requireAMonthlyAnniversary(snapshot, calculationDate);
        if (marketRate == null) {
            requireAParUnitPrice(snapshot);
        } else {
            requireAMarketRateThatDiscounts(snapshot, marketRate);
        }
    }

    private static void requireADateInsideTheTerm(SecuritySnapshot snapshot, LocalDate calculationDate) {
        if (calculationDate.isBefore(snapshot.issueDate())) {
            throw new NotCalculableException("calculation-date-before-issue",
                    calculationDate + " is before the issue date of " + snapshot.code() + ", " + snapshot.issueDate()
                            + ". Please choose a later calculation date.",
                    Map.of("issueDate", snapshot.issueDate()));
        }
        if (calculationDate.isBefore(snapshot.compoundingStartDate())) {
            throw new NotCalculableException("calculation-date-before-compounding-start",
                    calculationDate + " is before the compounding start date of " + snapshot.code() + ", "
                            + snapshot.compoundingStartDate() + ". Please choose a later calculation date.",
                    Map.of("compoundingStartDate", snapshot.compoundingStartDate()));
        }
        if (!calculationDate.isBefore(snapshot.maturityDate())) {
            throw new NotCalculableException("calculation-date-not-before-maturity",
                    calculationDate + " is not before the maturity date of " + snapshot.code() + ", " + snapshot.maturityDate()
                            + ", and no payment remains after that date. Please choose an earlier calculation date.",
                    Map.of("maturityDate", snapshot.maturityDate()));
        }
    }

    private static void requireAMonthlyAnniversary(SecuritySnapshot snapshot, LocalDate calculationDate) {
        if (snapshot.indexValueType() != IndexValueType.MONTHLY_INDEX_NUMBER) {
            return;
        }
        MonthlyAnniversaries anniversaries = new MonthlyAnniversaries(snapshot.monthCountStartDate());
        if (anniversaries.include(calculationDate)) {
            return;
        }
        Map<String, Object> fields = new HashMap<>();
        fields.put("date", calculationDate);
        fields.put("monthCountStartDate", snapshot.monthCountStartDate());
        fields.put("indexCode", snapshot.indexCode());
        fields.put("previousAnniversary", insideTheTerm(snapshot, anniversaries.latestBefore(calculationDate)));
        fields.put("nextAnniversary", insideTheTerm(snapshot, anniversaries.firstAfter(calculationDate)));
        throw new NotCalculableException("calculation-date-not-monthly-anniversary",
                calculationDate + " is not a monthly anniversary of " + snapshot.monthCountStartDate() + ", the date from which the months of "
                        + snapshot.indexCode() + " are counted for " + snapshot.code() + ", and " + snapshot.indexCode()
                        + " has one value a month. Please choose a calculation date on a monthly anniversary.",
                fields);
    }

    @Nullable
    private static LocalDate insideTheTerm(SecuritySnapshot snapshot, LocalDate anniversary) {
        return snapshot.allowsCalculationOn(anniversary) ? anniversary : null;
    }

    private static void requireAParUnitPrice(SecuritySnapshot snapshot) {
        if (!snapshot.hasParUnitPrice()) {
            throw new NotCalculableException("par-unit-price-not-available",
                    snapshot.code() + " is fixed-rate and has no contractual rate, so it has no par unit price (PU par)."
                            + " Please give a market rate to calculate its unit price (PU).",
                    Map.of("modalityCode", snapshot.modalityCode()));
        }
    }

    private static void requireAMarketRateThatDiscounts(SecuritySnapshot snapshot, BigDecimal marketRate) {
        if (snapshot.category() != Category.FIXED_RATE) {
            throw new NotCalculableException("market-rate-not-allowed",
                    snapshot.code() + " is not fixed-rate, so it has no unit price (PU) and takes no market rate."
                            + " Please calculate it without a market rate.",
                    Map.of("modalityCode", snapshot.modalityCode()));
        }
        if (marketRate.compareTo(BigDecimal.ONE.negate()) <= 0) {
            throw new NotCalculableException("market-rate-too-low",
                    "A market rate of " + marketRate.toPlainString() + " has no unit price (PU), because the formula holds only for a rate"
                            + " greater than -1. Please give a market rate greater than -1.",
                    Map.of());
        }
        Integer inputDecimalPlaces = snapshot.inputDecimalPlaces();
        if (inputDecimalPlaces != null && marketRate.scale() > inputDecimalPlaces) {
            throw new NotCalculableException("market-rate-too-many-decimal-places",
                    "The market rate " + marketRate.toPlainString() + " has more than " + inputDecimalPlaces
                            + " decimal places, the input limit of the modality " + snapshot.modalityCode()
                            + ". Please give a market rate with fewer decimal places.",
                    Map.of("inputDecimalPlaces", inputDecimalPlaces));
        }
    }
}
