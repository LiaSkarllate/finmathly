package dev.liaskarllate.finmathly.calculation.schedule;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;

import dev.liaskarllate.finmathly.calculation.cut.IntermediateCut;
import dev.liaskarllate.finmathly.calculation.index.IndexFactorCalculators;
import dev.liaskarllate.finmathly.calculation.interest.CompoundInterest;
import dev.liaskarllate.finmathly.calculation.security.IndexFactorApplication;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshot;

/**
 * The factors of one security, each cut by the intermediate cut rule of its
 * modality. A factor that the security does not have is 1.
 */
public final class SecurityFactors {

    private final SecuritySnapshot snapshot;
    private final IndexFactorCalculators calculators;
    private final IntermediateCut cut;

    public SecurityFactors(SecuritySnapshot snapshot, IndexFactorCalculators calculators) {
        this.snapshot = snapshot;
        this.calculators = calculators;
        this.cut = snapshot.intermediateCut();
    }

    /**
     * Returns the term in years of the contractual rate, from the start of
     * an interest period to a date inside it.
     *
     * @param periodEnd the end of that interest period
     */
    public BigDecimal termInYears(LocalDate periodStart, LocalDate date, LocalDate periodEnd) {
        return cut.apply(snapshot.contractualRateDayCountConvention().termInYears(periodStart, date, periodEnd));
    }

    public BigDecimal rateFactor(LocalDate periodStart, LocalDate date, LocalDate periodEnd) {
        if (!snapshot.hasContractualRate()) {
            return cut.apply(BigDecimal.ONE);
        }
        return cut.apply(CompoundInterest.compoundingFactor(snapshot.contractualRate(), termInYears(periodStart, date, periodEnd)));
    }

    /** Returns the index factor of the index of the security from start to end: start is included, end is not. */
    public BigDecimal indexFactor(LocalDate start, LocalDate end) {
        return calculators.forType(snapshot.indexValueType())
                .indexFactor(snapshot.indexId(), snapshot.monthCountStartDate(), start, end, snapshot.indexPercentage(), cut);
    }

    /**
     * Returns the compounding factor of the security from the start of an
     * interest period to a date inside it: its rate factor, multiplied by
     * its index factor when the index factor application is the rate factor.
     */
    public BigDecimal compoundingFactor(LocalDate periodStart, LocalDate date, LocalDate periodEnd) {
        BigDecimal rateFactor = rateFactor(periodStart, date, periodEnd);
        if (snapshot.indexFactorApplication() != IndexFactorApplication.RATE_FACTOR) {
            return rateFactor;
        }
        return cut.apply(rateFactor.multiply(indexFactor(periodStart, date), MathContext.DECIMAL128));
    }

    /** Returns the adjustment factor from the adjustment start date to the date. */
    public BigDecimal adjustmentFactor(LocalDate date) {
        if (snapshot.indexFactorApplication() != IndexFactorApplication.OUTSTANDING_FACE_VALUE) {
            return cut.apply(BigDecimal.ONE);
        }
        return indexFactor(snapshot.adjustmentStartDate(), date);
    }
}
