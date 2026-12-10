package dev.liaskarllate.finmathly.calculation.security;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.lang.Nullable;

import dev.liaskarllate.finmathly.calculation.cut.CutRule;
import dev.liaskarllate.finmathly.calculation.cut.IntermediateCut;
import dev.liaskarllate.finmathly.calculation.daycount.DayCountConvention;
import dev.liaskarllate.finmathly.calculation.daycount.DaysOverFixedBase;
import dev.liaskarllate.finmathly.calculation.index.IndexValueType;

/**
 * A security at one version, with the rules of its modality, its index and
 * its event schedule, as its security snapshot carries it. A field that does
 * not apply to the security is null.
 */
public record SecuritySnapshot(
        UUID securityId,
        int version,
        String code,
        String name,
        UUID modalityId,
        String modalityCode,
        Category category,
        @Nullable IndexFactorApplication indexFactorApplication,
        boolean hasContractualRate,
        @Nullable DayCountConvention contractualRateDayCountConvention,
        @Nullable DaysOverFixedBase marketRateDayCountConvention,
        @Nullable Integer inputDecimalPlaces,
        CutRule intermediateCutRule,
        @Nullable Integer intermediateDecimalPlaces,
        CutRule outputCutRule,
        @Nullable Integer outputDecimalPlaces,
        BigDecimal faceValueAtIssue,
        LocalDate issueDate,
        @Nullable LocalDate adjustmentStartDate,
        LocalDate compoundingStartDate,
        LocalDate maturityDate,
        @Nullable BigDecimal contractualRate,
        @Nullable UUID indexId,
        @Nullable String indexCode,
        @Nullable IndexValueType indexValueType,
        @Nullable BigDecimal indexPercentage,
        @Nullable AmortizationBase amortizationBase,
        List<Event> events) {

    /** Rejects a snapshot without a field that every security has, with a NullPointerException that names the field. */
    public SecuritySnapshot {
        Objects.requireNonNull(securityId, "securityId");
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(modalityId, "modalityId");
        Objects.requireNonNull(modalityCode, "modalityCode");
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(intermediateCutRule, "intermediateCutRule");
        Objects.requireNonNull(outputCutRule, "outputCutRule");
        Objects.requireNonNull(faceValueAtIssue, "faceValueAtIssue");
        Objects.requireNonNull(issueDate, "issueDate");
        Objects.requireNonNull(compoundingStartDate, "compoundingStartDate");
        Objects.requireNonNull(maturityDate, "maturityDate");
        events = List.copyOf(Objects.requireNonNull(events, "events"));
    }

    /**
     * Returns the date from which the months of a monthly index number are
     * counted: the adjustment start date when the index factor multiplies
     * the outstanding face value, and the compounding start date when it
     * multiplies the rate factor.
     */
    public LocalDate monthCountStartDate() {
        return indexFactorApplication == IndexFactorApplication.OUTSTANDING_FACE_VALUE ? adjustmentStartDate : compoundingStartDate;
    }

    /**
     * Says whether the security has a source of interest: a contractual
     * rate, or an index factor that multiplies the rate factor.
     */
    public boolean hasSourceOfInterest() {
        return hasContractualRate || indexFactorApplication == IndexFactorApplication.RATE_FACTOR;
    }

    /**
     * Says whether the security has a par unit price (PU par): every
     * security has one, except a fixed-rate security without a contractual
     * rate, whose contract only sets the face value it repays.
     */
    public boolean hasParUnitPrice() {
        return hasContractualRate || category != Category.FIXED_RATE;
    }

    /**
     * Says whether a price can be calculated on the date: a calculation date
     * is never before the issue date or the compounding start date, and is
     * always before the maturity date.
     */
    public boolean allowsCalculationOn(LocalDate date) {
        return !date.isBefore(issueDate) && !date.isBefore(compoundingStartDate) && date.isBefore(maturityDate);
    }

    public IntermediateCut intermediateCut() {
        return new IntermediateCut(intermediateCutRule, intermediateDecimalPlaces, modalityCode);
    }

    public BigDecimal cutByOutputRule(BigDecimal value) {
        return outputCutRule.cut(value, outputDecimalPlaces);
    }
}
