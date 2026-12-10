package dev.liaskarllate.finmathly.registry.security;

import static dev.liaskarllate.finmathly.registry.modality.EventType.AMORTIZATION;
import static dev.liaskarllate.finmathly.registry.modality.EventType.INTEREST_CAPITALIZATION;
import static dev.liaskarllate.finmathly.registry.modality.EventType.INTEREST_PAYMENT;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.stream.Stream;

import dev.liaskarllate.finmathly.registry.index.Index;
import dev.liaskarllate.finmathly.registry.index.IndexValueType;
import dev.liaskarllate.finmathly.registry.modality.Modalities;
import dev.liaskarllate.finmathly.registry.modality.Modality;

/** Securities that keep every rule, for the tests. */
public final class Securities {

    public static final Index IPCA = new Index("IPCA", "IPCA", IndexValueType.MONTHLY_INDEX_NUMBER);
    public static final Index DI = new Index("DI", "DI", IndexValueType.DAILY_RATE);

    private Securities() {
    }

    /** The NTN-B that matures on 15 May 2031, with its ten coupons before maturity. */
    public static SecurityDraft ntnB2031(Modality ntnB, Index ipca) {
        SecurityDraft draft = new SecurityDraft();
        draft.code = "NTN-B-150531";
        draft.name = "NTN-B May 2031";
        draft.modality = ntnB;
        draft.faceValueAtIssue = new BigDecimal("1000.00");
        draft.issueDate = LocalDate.of(2026, 1, 14);
        draft.compoundingStartDate = LocalDate.of(2025, 11, 15);
        draft.adjustmentStartDate = LocalDate.of(2000, 7, 15);
        draft.maturityDate = LocalDate.of(2031, 5, 15);
        draft.contractualRate = new BigDecimal("0.06");
        draft.index = ipca;
        draft.indexPercentage = new BigDecimal("1.00");
        Stream.iterate(LocalDate.of(2026, 5, 15), date -> date.plusMonths(6)).limit(10)
                .forEach(date -> draft.withEvent(date.toString(), INTEREST_PAYMENT, null));
        return draft;
    }

    public static SecurityDraft ntnB2031() {
        return ntnB2031(Modalities.ntnB(), IPCA);
    }

    /** An LTN, which only repays its face value at maturity. */
    public static SecurityDraft ltn2029() {
        SecurityDraft draft = new SecurityDraft();
        draft.code = "LTN-010129";
        draft.name = "LTN January 2029";
        draft.modality = Modalities.ltn();
        draft.faceValueAtIssue = new BigDecimal("1000.00");
        draft.issueDate = LocalDate.of(2026, 1, 9);
        draft.compoundingStartDate = LocalDate.of(2026, 1, 9);
        draft.maturityDate = LocalDate.of(2029, 1, 1);
        return draft;
    }

    /** An NTN-F, fixed-rate, with a coupon every 1 January and 1 July. */
    public static SecurityDraft ntnF2029() {
        SecurityDraft draft = ltn2029();
        draft.code = "NTN-F-010129";
        draft.name = "NTN-F January 2029";
        draft.modality = Modalities.ntnF();
        draft.compoundingStartDate = LocalDate.of(2026, 1, 1);
        draft.contractualRate = new BigDecimal("0.10");
        Stream.iterate(LocalDate.of(2026, 7, 1), date -> date.plusMonths(6)).limit(5)
                .forEach(date -> draft.withEvent(date.toString(), INTEREST_PAYMENT, null));
        return draft;
    }

    /**
     * A debenture of three years that capitalizes its first interest, then
     * pays interest every six months and amortizes half of its face value at
     * issue (VNE) one year before maturity.
     */
    public static SecurityDraft diDebenture2029() {
        SecurityDraft draft = new SecurityDraft();
        draft.code = "DEB-DI-150129";
        draft.name = "Debenture DI + 2% January 2029";
        draft.modality = Modalities.diDebenture();
        draft.faceValueAtIssue = new BigDecimal("1000.00");
        draft.issueDate = LocalDate.of(2026, 1, 15);
        draft.compoundingStartDate = LocalDate.of(2026, 1, 20);
        draft.maturityDate = LocalDate.of(2029, 1, 15);
        draft.contractualRate = new BigDecimal("0.02");
        draft.index = DI;
        draft.indexPercentage = new BigDecimal("1.00");
        draft.amortizationBase = AmortizationBase.FACE_VALUE_AT_ISSUE;
        return draft.withEvent("2026-07-15", INTEREST_CAPITALIZATION, null)
                .withEvent("2027-01-15", INTEREST_PAYMENT, null)
                .withEvent("2027-07-15", INTEREST_PAYMENT, null)
                .withEvent("2028-01-15", INTEREST_PAYMENT, null)
                .withEvent("2028-01-15", AMORTIZATION, "0.5")
                .withEvent("2028-07-15", INTEREST_PAYMENT, null);
    }
}
