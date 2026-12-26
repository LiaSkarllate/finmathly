package dev.liaskarllate.finmathly.registry.security;

import static dev.liaskarllate.finmathly.registry.modality.EventType.AMORTIZATION;
import static dev.liaskarllate.finmathly.registry.modality.EventType.INTEREST_CAPITALIZATION;
import static dev.liaskarllate.finmathly.registry.modality.EventType.INTEREST_PAYMENT;
import static dev.liaskarllate.finmathly.registry.rule.BrokenRules.assertBroken;
import static dev.liaskarllate.finmathly.registry.security.Securities.diDebenture2029;
import static dev.liaskarllate.finmathly.registry.security.Securities.ltn2029;
import static dev.liaskarllate.finmathly.registry.security.Securities.ntnB2031;
import static dev.liaskarllate.finmathly.registry.security.Securities.ntnF2029;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.registry.modality.Category;
import dev.liaskarllate.finmathly.registry.modality.CutRule;
import dev.liaskarllate.finmathly.registry.modality.DaysOverFixedBase;
import dev.liaskarllate.finmathly.registry.modality.IndexFactorApplication;
import dev.liaskarllate.finmathly.registry.modality.Modalities;
import dev.liaskarllate.finmathly.registry.modality.Modality;
import dev.liaskarllate.finmathly.registry.modality.ModalityRules;

class SecurityAttributesTest {

    private static final Map<String, Object> NO_FIELD = Map.of();

    private static LocalDate date(String date) {
        return LocalDate.parse(date);
    }

    private static void assertAccepted(SecurityDraft draft) {
        assertThatCode(draft::build).doesNotThrowAnyException();
    }

    /** A debenture whose index factor of the IPCA multiplies its rate factor, so its months are counted from the compounding start date. */
    private static SecurityDraft ipcaDebentureFromJanuary20() {
        Modality ipcaOnTheRateFactor = new Modality("DEBENTURE-IPCA", "Debenture IPCA", new ModalityRules(Category.HYBRID,
                IndexFactorApplication.RATE_FACTOR, true, DaysOverFixedBase.BUSINESS_252, null, null, CutRule.NONE, null,
                CutRule.NONE, null, true, false, false));

        return ntnB2031().with(draft -> {
            draft.modality = ipcaOnTheRateFactor;
            draft.adjustmentStartDate = null;
            draft.issueDate = date("2026-01-20");
            draft.compoundingStartDate = date("2026-01-20");
            draft.maturityDate = date("2029-01-20");
            draft.events.clear();
        });
    }

    @Test
    void acceptsSecuritiesThatKeepEveryRule() {
        assertAccepted(ntnB2031());
        assertAccepted(ltn2029());
        assertAccepted(ntnF2029());
        assertAccepted(diDebenture2029());
        assertAccepted(ipcaDebentureFromJanuary20());
    }

    @Test
    void theFaceValueAtIssueIsGreaterThanZero() {
        assertBroken("face-value-at-issue-not-positive", NO_FIELD,
                ltn2029().with(draft -> draft.faceValueAtIssue = new BigDecimal("0.00"))::build);
    }

    @Test
    void theMaturityDateIsAfterTheIssueDate() {
        assertBroken("maturity-not-after-issue",
                Map.of("maturityDate", date("2026-01-09"), "issueDate", date("2026-01-09")),
                ltn2029().with(draft -> draft.maturityDate = draft.issueDate)::build);
    }

    @Test
    void theMaturityDateIsAfterTheCompoundingStartDate() {
        assertBroken("maturity-not-after-compounding-start",
                Map.of("maturityDate", date("2029-01-01"), "compoundingStartDate", date("2029-01-01")),
                ltn2029().with(draft -> draft.compoundingStartDate = draft.maturityDate)::build);
    }

    @Test
    void theAdjustmentStartDateIsNotAfterTheCompoundingStartDate() {
        assertBroken("adjustment-start-after-compounding-start",
                Map.of("adjustmentStartDate", date("2025-12-15"), "compoundingStartDate", date("2025-11-15")),
                ntnB2031().with(draft -> draft.adjustmentStartDate = date("2025-12-15"))::build);
    }

    @Test
    void theContractualRateIsGreaterThanMinusOneSoItMayBeNegative() {
        assertAccepted(diDebenture2029().with(draft -> draft.contractualRate = new BigDecimal("-0.5")));
        assertBroken("contractual-rate-too-low", NO_FIELD,
                diDebenture2029().with(draft -> draft.contractualRate = new BigDecimal("-1"))::build);
    }

    @Test
    void theIndexPercentageIsGreaterThanZero() {
        assertBroken("index-percentage-not-positive", NO_FIELD,
                diDebenture2029().with(draft -> draft.indexPercentage = new BigDecimal("0.00"))::build);
    }

    @Test
    void aFixedRateSecurityHasNoIndex() {
        assertBroken("index-not-allowed", Map.of("modalityCode", "LTN"), ltn2029().with(draft -> {
            draft.index = Securities.DI;
            draft.indexPercentage = new BigDecimal("1.00");
        })::build);
    }

    @Test
    void aFloatingRateOrHybridSecurityHasAnIndex() {
        assertBroken("index-required", Map.of("modalityCode", "DEBENTURE-DI"), diDebenture2029().with(draft -> {
            draft.index = null;
            draft.indexPercentage = null;
        })::build);
    }

    @Test
    void theIndexAndTheIndexPercentageAreBothPresentOrBothAbsent() {
        assertBroken("index-percentage-required", NO_FIELD,
                diDebenture2029().with(draft -> draft.indexPercentage = null)::build);
        assertBroken("index-percentage-not-allowed", NO_FIELD,
                ltn2029().with(draft -> draft.indexPercentage = new BigDecimal("1.00"))::build);
    }

    @Test
    void theContractualRateIsPresentIfAndOnlyIfTheModalityHasAContractualRate() {
        assertBroken("contractual-rate-required", Map.of("modalityCode", "NTN-F"),
                ntnF2029().with(draft -> draft.contractualRate = null)::build);
        assertBroken("contractual-rate-not-allowed", Map.of("modalityCode", "LTN"),
                ltn2029().with(draft -> draft.contractualRate = new BigDecimal("0.10"))::build);
    }

    @Test
    void theAdjustmentStartDateIsPresentIfAndOnlyIfTheIndexFactorMultipliesTheOutstandingFaceValue() {
        assertBroken("adjustment-start-required", Map.of("modalityCode", "NTN-B"),
                ntnB2031().with(draft -> draft.adjustmentStartDate = null)::build);
        assertBroken("adjustment-start-not-allowed", Map.of("modalityCode", "DEBENTURE-DI"),
                diDebenture2029().with(draft -> draft.adjustmentStartDate = draft.compoundingStartDate)::build);
    }

    @Test
    void noTypedValueHasMoreDecimalPlacesThanTheInputLimitOfTheModality() {
        assertBroken("too-many-decimal-places", Map.of("field", "faceValueAtIssue", "inputDecimalPlaces", 4),
                diDebenture2029().with(draft -> draft.faceValueAtIssue = new BigDecimal("1000.00001"))::build);
        assertBroken("too-many-decimal-places", Map.of("field", "contractualRate", "inputDecimalPlaces", 4),
                diDebenture2029().with(draft -> draft.contractualRate = new BigDecimal("0.02005"))::build);
        assertBroken("too-many-decimal-places", Map.of("field", "indexPercentage", "inputDecimalPlaces", 4),
                diDebenture2029().with(draft -> draft.indexPercentage = new BigDecimal("1.00005"))::build);
        assertBroken("too-many-decimal-places",
                Map.of("field", "amortizationFraction", "inputDecimalPlaces", 4, "eventDate", date("2027-07-15")),
                diDebenture2029().withEvent("2027-07-15", AMORTIZATION, "0.12345")::build);
    }

    @Test
    void theInputLimitCountsThePlacesAsTypedWithTheZerosAtTheEnd() {
        assertBroken("too-many-decimal-places", Map.of("field", "contractualRate", "inputDecimalPlaces", 4),
                diDebenture2029().with(draft -> draft.contractualRate = new BigDecimal("0.02000"))::build);
    }

    @Test
    void aModalityWithoutAnInputLimitAcceptsAnyNumberOfDecimalPlaces() {
        assertAccepted(ltn2029().with(draft -> draft.faceValueAtIssue = new BigDecimal("1000.000000000001")));
    }

    @Test
    void everyEventIsOfATypeThatTheModalityAllows() {
        assertBroken("event-type-not-allowed",
                Map.of("eventDate", date("2027-01-01"), "eventType", INTEREST_CAPITALIZATION, "modalityCode", "LTN"),
                ltn2029().withEvent("2027-01-01", INTEREST_CAPITALIZATION, null)::build);
    }

    @Test
    void everyEventFallsAfterTheIssueDateAndTheCompoundingStartDateAndBeforeTheMaturityDate() {
        assertBroken("event-out-of-term", Map.of("eventDate", date("2026-01-15")),
                diDebenture2029().withEvent("2026-01-15", AMORTIZATION, "0.1")::build);
        assertBroken("event-out-of-term", Map.of("eventDate", date("2026-01-20")),
                diDebenture2029().withEvent("2026-01-20", AMORTIZATION, "0.1")::build);
        assertBroken("event-out-of-term", Map.of("eventDate", date("2029-01-15")),
                diDebenture2029().withEvent("2029-01-15", AMORTIZATION, "0.1")::build);
    }

    @Test
    void theAmortizationBaseIsPresentIfAndOnlyIfTheEventScheduleHasAnAmortization() {
        assertBroken("amortization-base-required", NO_FIELD,
                diDebenture2029().with(draft -> draft.amortizationBase = null)::build);
        assertBroken("amortization-base-not-allowed", NO_FIELD,
                ntnB2031().with(draft -> draft.amortizationBase = AmortizationBase.OUTSTANDING_FACE_VALUE)::build);
    }

    @Test
    void withoutAnInterestCapitalizationTheAmortizationFractionsOnTheFaceValueAtIssueAddUpToLessThanOne() {
        assertBroken("amortizations-repay-face-value", NO_FIELD, diDebenture2029().withoutEventOn("2026-07-15")
                .withEvent("2027-01-15", AMORTIZATION, "0.5")::build);
    }

    @Test
    void withAnInterestCapitalizationTheAmortizationFractionsOnTheFaceValueAtIssueMayAddUpToOne() {
        assertAccepted(diDebenture2029().withEvent("2027-01-15", AMORTIZATION, "0.5"));
    }

    @Test
    void theAmortizationFractionsOnTheOutstandingFaceValueMayAddUpToOne() {
        assertAccepted(diDebenture2029().withoutEventOn("2026-07-15").withEvent("2027-01-15", AMORTIZATION, "0.5")
                .with(draft -> draft.amortizationBase = AmortizationBase.OUTSTANDING_FACE_VALUE));
    }

    @Test
    void withAMonthlyIndexNumberOnTheOutstandingFaceValueEveryDateFallsOnAMonthlyAnniversaryOfTheAdjustmentStartDate() {
        assertBroken("date-not-monthly-anniversary",
                Map.of("date", date("2031-05-16"), "monthCountStartDate", date("2000-07-15"), "indexCode", "IPCA"),
                ntnB2031().with(draft -> draft.maturityDate = date("2031-05-16"))::build);
    }

    @Test
    void withAMonthlyIndexNumberOnTheRateFactorEveryDateFallsOnAMonthlyAnniversaryOfTheCompoundingStartDate() {
        assertBroken("date-not-monthly-anniversary",
                Map.of("date", date("2027-01-15"), "monthCountStartDate", date("2026-01-20"), "indexCode", "IPCA"),
                ipcaDebentureFromJanuary20().withEvent("2027-01-15", INTEREST_PAYMENT, null)::build);
    }

    @Test
    void withADailyRateNoDateNeedsToFallOnAMonthlyAnniversary() {
        assertAccepted(diDebenture2029().withEvent("2027-03-03", AMORTIZATION, "0.1"));
    }

    @Test
    void withBusinessDaysOver2TimesTheSemiannualInterestPeriodEveryInterestPeriodLastsSixMonths() {
        assertBroken("interest-period-not-semiannual", Map.of("interestPeriodStartDate", date("2026-07-01"),
                "interestPeriodEndDate", date("2027-07-01"), "modalityCode", "NTN-F"),
                ntnF2029().withoutEventOn("2027-01-01")::build);
    }

    @Test
    void theSemestersOfASecurityWithAMonthlyIndexNumberStartOnAMonthlyAnniversaryOfItsMonthCountStartDate() {
        assertBroken("interest-period-not-semiannual", Map.of("interestPeriodStartDate", date("2025-11-14"),
                "interestPeriodEndDate", date("2026-05-15"), "modalityCode", "NTN-B"),
                ntnB2031().with(draft -> draft.compoundingStartDate = date("2025-11-14"))::build);
    }

    @Test
    void theSemestersOfASecurityWithoutAMonthlyIndexNumberAreCountedFromItsCompoundingStartDate() {
        assertBroken("interest-period-not-semiannual", Map.of("interestPeriodStartDate", date("2026-01-02"),
                "interestPeriodEndDate", date("2026-07-01"), "modalityCode", "NTN-F"),
                ntnF2029().with(draft -> draft.compoundingStartDate = date("2026-01-02"))::build);
    }
}
