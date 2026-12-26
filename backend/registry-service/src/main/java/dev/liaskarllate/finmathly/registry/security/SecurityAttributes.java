package dev.liaskarllate.finmathly.registry.security;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import dev.liaskarllate.finmathly.registry.index.Index;
import dev.liaskarllate.finmathly.registry.index.IndexValueType;
import dev.liaskarllate.finmathly.registry.modality.Category;
import dev.liaskarllate.finmathly.registry.modality.DaysOverPeriodBase;
import dev.liaskarllate.finmathly.registry.modality.IndexFactorApplication;
import dev.liaskarllate.finmathly.registry.modality.Modality;
import dev.liaskarllate.finmathly.registry.modality.ModalityRules;
import dev.liaskarllate.finmathly.registry.rule.BrokenRuleException;

/**
 * An attribute that does not apply is null. Attributes that break a rule of
 * the security or of its modality cannot be built: the constructor rejects
 * them with the error of the first rule that they break.
 */
public record SecurityAttributes(
        String code,
        String name,
        Modality modality,
        BigDecimal faceValueAtIssue,
        LocalDate issueDate,
        LocalDate compoundingStartDate,
        LocalDate adjustmentStartDate,
        LocalDate maturityDate,
        BigDecimal contractualRate,
        Index index,
        BigDecimal indexPercentage,
        AmortizationBase amortizationBase,
        EventSchedule eventSchedule) {

    private static final BigDecimal MINUS_ONE = BigDecimal.ONE.negate();

    public SecurityAttributes(String code, String name, Modality modality, BigDecimal faceValueAtIssue,
            LocalDate issueDate, LocalDate compoundingStartDate, LocalDate adjustmentStartDate, LocalDate maturityDate,
            BigDecimal contractualRate, Index index, BigDecimal indexPercentage, AmortizationBase amortizationBase,
            EventSchedule eventSchedule) {
        this.code = code;
        this.name = name;
        this.modality = modality;
        this.faceValueAtIssue = faceValueAtIssue;
        this.issueDate = issueDate;
        this.compoundingStartDate = compoundingStartDate;
        this.adjustmentStartDate = adjustmentStartDate;
        this.maturityDate = maturityDate;
        this.contractualRate = contractualRate;
        this.index = index;
        this.indexPercentage = indexPercentage;
        this.amortizationBase = amortizationBase;
        this.eventSchedule = eventSchedule;

        requireValuesInRange();
        requireRemunerationOfTheModality();
        requireInputLimitOfTheModality();
        requireEventsThatTheModalityAllowsInsideTheTerm();
        requireAmortizationBaseOfTheEventSchedule();
        requireWholeMonthsOfAMonthlyIndexNumber();
        requireSemiannualInterestPeriods();
    }

    private void requireValuesInRange() {
        if (faceValueAtIssue.signum() <= 0) {
            throw new BrokenRuleException("face-value-at-issue-not-positive",
                    "The face value at issue (VNE) is not greater than 0. Please type a greater face value.", Map.of());
        }

        if (!maturityDate.isAfter(issueDate)) {
            throw new BrokenRuleException("maturity-not-after-issue",
                    "The maturity date, " + maturityDate + ", is not after the issue date, " + issueDate
                            + ". Please choose a later maturity date.",
                    Map.of("maturityDate", maturityDate, "issueDate", issueDate));
        }

        if (!maturityDate.isAfter(compoundingStartDate)) {
            throw new BrokenRuleException("maturity-not-after-compounding-start",
                    "The maturity date, " + maturityDate + ", is not after the compounding start date, "
                            + compoundingStartDate + ". Please choose a later maturity date.",
                    Map.of("maturityDate", maturityDate, "compoundingStartDate", compoundingStartDate));
        }

        if (adjustmentStartDate != null && adjustmentStartDate.isAfter(compoundingStartDate)) {
            throw new BrokenRuleException("adjustment-start-after-compounding-start",
                    "The adjustment start date, " + adjustmentStartDate + ", is after the compounding start date, "
                            + compoundingStartDate + ". Please choose an adjustment start date up to "
                            + compoundingStartDate + ".",
                    Map.of("adjustmentStartDate", adjustmentStartDate, "compoundingStartDate", compoundingStartDate));
        }

        if (contractualRate != null && contractualRate.compareTo(MINUS_ONE) <= 0) {
            throw new BrokenRuleException("contractual-rate-too-low",
                    "A contractual rate of -1 or less has no rate factor. Please type a rate greater than -1.", Map.of());
        }

        if (indexPercentage != null && indexPercentage.signum() <= 0) {
            throw new BrokenRuleException("index-percentage-not-positive",
                    "The index percentage is not greater than 0. Please type a greater index percentage.", Map.of());
        }
    }

    private void requireRemunerationOfTheModality() {
        ModalityRules rules = modality.getRules();
        boolean fixedRate = rules.category() == Category.FIXED_RATE;

        if (fixedRate && index != null) {
            throw brokenRuleOfTheModality("index-not-allowed",
                    " is fixed-rate, and this security has an index. Please clear its index.");
        }

        if (!fixedRate && index == null) {
            throw brokenRuleOfTheModality("index-required",
                    " is not fixed-rate, and this security has no index. Please choose its index.");
        }

        if (index != null && indexPercentage == null) {
            throw new BrokenRuleException("index-percentage-required",
                    "This security has an index and no index percentage. Please type its index percentage.", Map.of());
        }

        if (index == null && indexPercentage != null) {
            throw new BrokenRuleException("index-percentage-not-allowed",
                    "This security has an index percentage and no index. Please choose its index, or clear its index"
                            + " percentage.",
                    Map.of());
        }

        if (rules.hasContractualRate() && contractualRate == null) {
            throw brokenRuleOfTheModality("contractual-rate-required",
                    " has a contractual rate, and this security has none. Please type its contractual rate.");
        }

        if (!rules.hasContractualRate() && contractualRate != null) {
            throw brokenRuleOfTheModality("contractual-rate-not-allowed",
                    " has no contractual rate, and this security has one. Please clear its contractual rate.");
        }

        if (adjustsTheFaceValue() && adjustmentStartDate == null) {
            throw brokenRuleOfTheModality("adjustment-start-required",
                    " adjusts the face value by its index, and this security has no adjustment start date. Please type it.");
        }

        if (!adjustsTheFaceValue() && adjustmentStartDate != null) {
            throw brokenRuleOfTheModality("adjustment-start-not-allowed",
                    " does not adjust the face value, and this security has an adjustment start date. Please clear it.");
        }
    }

    private BrokenRuleException brokenRuleOfTheModality(String type, String whatTheModalitySets) {
        return new BrokenRuleException(type, modality.getCode() + whatTheModalitySets,
                Map.of("modalityCode", modality.getCode()));
    }

    private boolean adjustsTheFaceValue() {
        return modality.getRules().indexFactorApplication() == IndexFactorApplication.OUTSTANDING_FACE_VALUE;
    }

    private void requireInputLimitOfTheModality() {
        Integer inputDecimalPlaces = modality.getRules().inputDecimalPlaces();

        if (inputDecimalPlaces == null) {
            return;
        }

        requireWithin(inputDecimalPlaces, faceValueAtIssue, Map.of("field", "faceValueAtIssue"));
        requireWithin(inputDecimalPlaces, contractualRate, Map.of("field", "contractualRate"));
        requireWithin(inputDecimalPlaces, indexPercentage, Map.of("field", "indexPercentage"));

        for (Event event : eventSchedule.events()) {
            requireWithin(inputDecimalPlaces, event.getAmortizationFraction(),
                    Map.of("field", "amortizationFraction", "eventDate", event.getEventDate()));
        }
    }

    // The scale counts the places as the user typed them, zeros at the end included.
    private static void requireWithin(int inputDecimalPlaces, BigDecimal value, Map<String, Object> field) {
        if (value != null && value.scale() > inputDecimalPlaces) {
            Map<String, Object> fields = new HashMap<>(field);
            fields.put("inputDecimalPlaces", inputDecimalPlaces);

            throw new BrokenRuleException("too-many-decimal-places",
                    value.toPlainString() + " has more than " + inputDecimalPlaces
                            + " decimal places, the most that the modality accepts. Please type fewer decimal places.",
                    fields);
        }
    }

    private void requireEventsThatTheModalityAllowsInsideTheTerm() {
        for (Event event : eventSchedule.events()) {
            LocalDate eventDate = event.getEventDate();

            if (!modality.allows(event.getEventType())) {
                throw new BrokenRuleException("event-type-not-allowed",
                        modality.getCode() + " does not allow the " + event.getEventType() + " event on " + eventDate
                                + ". Please remove it.",
                        Map.of("eventDate", eventDate, "eventType", event.getEventType(), "modalityCode",
                                modality.getCode()));
            }

            if (!eventDate.isAfter(issueDate) || !eventDate.isAfter(compoundingStartDate)
                    || !eventDate.isBefore(maturityDate)) {
                throw new BrokenRuleException("event-out-of-term",
                        "The event on " + eventDate + " is not after the issue date and the compounding start date"
                                + " and before the maturity date. Please move or remove it.",
                        Map.of("eventDate", eventDate));
            }
        }
    }

    private void requireAmortizationBaseOfTheEventSchedule() {
        if (eventSchedule.hasAmortization() && amortizationBase == null) {
            throw new BrokenRuleException("amortization-base-required",
                    "The event schedule has amortizations and no amortization base. Please choose it.", Map.of());
        }

        if (!eventSchedule.hasAmortization() && amortizationBase != null) {
            throw new BrokenRuleException("amortization-base-not-allowed",
                    "The event schedule has no amortization, and the security has an amortization base. Please clear it.",
                    Map.of());
        }

        // An interest capitalization raises the outstanding face value (VNe),
        // so with one the fractions on the face value at issue may pass 1.
        if (amortizationBase == AmortizationBase.FACE_VALUE_AT_ISSUE && !eventSchedule.hasInterestCapitalization()
                && eventSchedule.sumOfAmortizationFractions().compareTo(BigDecimal.ONE) >= 0) {
            throw new BrokenRuleException("amortizations-repay-face-value",
                    "The amortization fractions on the face value at issue (VNE) add up to 1 or more, and only the"
                            + " final amortization repays the whole face value. Please lower them.",
                    Map.of());
        }
    }

    private boolean hasMonthlyIndexNumber() {
        return index != null && index.getValueType() == IndexValueType.MONTHLY_INDEX_NUMBER;
    }

    private LocalDate monthCountStartDate() {
        return adjustsTheFaceValue() ? adjustmentStartDate : compoundingStartDate;
    }

    private void requireWholeMonthsOfAMonthlyIndexNumber() {
        if (!hasMonthlyIndexNumber()) {
            return;
        }

        MonthlyAnniversaries anniversaries = new MonthlyAnniversaries(monthCountStartDate());

        Stream.concat(eventSchedule.events().stream().map(Event::getEventDate), Stream.of(maturityDate))
                .filter(date -> !anniversaries.include(date))
                .findFirst()
                .ifPresent(date -> {
                    throw new BrokenRuleException("date-not-monthly-anniversary",
                            date + " is not a monthly anniversary of " + monthCountStartDate() + ", and "
                                    + index.getCode() + " has one value a month. Please move it to a monthly anniversary.",
                            Map.of("date", date, "monthCountStartDate", monthCountStartDate(), "indexCode",
                                    index.getCode()));
                });
    }

    private void requireSemiannualInterestPeriods() {
        if (modality.getRules().contractualRateDayCountConvention() != DaysOverPeriodBase.BUSINESS_SEMIANNUAL) {
            return;
        }

        MonthlyAnniversaries anniversaries = new MonthlyAnniversaries(
                hasMonthlyIndexNumber() ? monthCountStartDate() : compoundingStartDate);

        for (InterestPeriod period : eventSchedule.interestPeriods(compoundingStartDate, maturityDate)) {
            if (!anniversaries.include(period.startDate())
                    || !anniversaries.sixthAfter(period.startDate()).equals(period.endDate())) {
                throw new BrokenRuleException("interest-period-not-semiannual",
                        "The interest period from " + period.startDate() + " to " + period.endDate()
                                + " does not last six months, and " + modality.getCode()
                                + " counts business days over 2 times the semiannual interest period."
                                + " Please correct the interest events.",
                        Map.of("interestPeriodStartDate", period.startDate(), "interestPeriodEndDate", period.endDate(),
                                "modalityCode", modality.getCode()));
            }
        }
    }
}
