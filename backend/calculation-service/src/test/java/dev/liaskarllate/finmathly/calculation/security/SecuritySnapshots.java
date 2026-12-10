package dev.liaskarllate.finmathly.calculation.security;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import dev.liaskarllate.finmathly.calculation.cut.CutRule;
import dev.liaskarllate.finmathly.calculation.daycount.DayCountConvention;
import dev.liaskarllate.finmathly.calculation.daycount.DaysOverFixedBase;
import dev.liaskarllate.finmathly.calculation.daycount.DaysOverPeriodBase;
import dev.liaskarllate.finmathly.calculation.index.IndexValueType;

/** Security snapshots for the tests, each changed field by field before it is built. */
public final class SecuritySnapshots {

    public static final UUID IPCA = UUID.fromString("0192f4a0-3b1d-7e5c-8a27-4d6f9e1c2b84");
    public static final UUID DI = UUID.fromString("0192f4a0-3b1d-7e5c-8a27-4d6f9e1c2b99");

    private UUID securityId = UUID.fromString("0192f4a1-7c3e-7b2a-9d41-5e8f2c6a1b03");
    private int version = 1;
    private String code;
    private String name;
    private UUID modalityId = UUID.fromString("0192f49f-1a2b-7c3d-8e4f-5a6b7c8d9e01");
    private String modalityCode;
    private Category category;
    private IndexFactorApplication indexFactorApplication;
    private DayCountConvention contractualRateDayCountConvention;
    private DaysOverFixedBase marketRateDayCountConvention;
    private Integer inputDecimalPlaces = 8;
    private CutRule intermediateCutRule = CutRule.TRUNCATE;
    private Integer intermediateDecimalPlaces = 14;
    private CutRule outputCutRule = CutRule.TRUNCATE;
    private Integer outputDecimalPlaces = 6;
    private BigDecimal faceValueAtIssue = new BigDecimal("1000.00");
    private LocalDate issueDate;
    private LocalDate adjustmentStartDate;
    private LocalDate compoundingStartDate;
    private LocalDate maturityDate;
    private BigDecimal contractualRate;
    private UUID indexId;
    private String indexCode;
    private IndexValueType indexValueType;
    private BigDecimal indexPercentage;
    private AmortizationBase amortizationBase;
    private final List<Event> events = new ArrayList<>();

    private SecuritySnapshots() {
    }

    /** The NTN-B maturing on 15 May 2031, the security snapshot of README 4.5.2. */
    public static SecuritySnapshots ntnB2031() {
        SecuritySnapshots ntnB = new SecuritySnapshots();
        ntnB.code = "NTN-B-150531";
        ntnB.name = "NTN-B May 2031";
        ntnB.modalityCode = "NTN-B";
        ntnB.category = Category.HYBRID;
        ntnB.indexFactorApplication = IndexFactorApplication.OUTSTANDING_FACE_VALUE;
        ntnB.contractualRateDayCountConvention = DaysOverPeriodBase.BUSINESS_SEMIANNUAL;
        ntnB.issueDate = LocalDate.of(2026, 1, 14);
        ntnB.adjustmentStartDate = LocalDate.of(2000, 7, 15);
        ntnB.compoundingStartDate = LocalDate.of(2025, 11, 15);
        ntnB.maturityDate = LocalDate.of(2031, 5, 15);
        ntnB.contractualRate = new BigDecimal("0.06");
        ntnB.indexId = IPCA;
        ntnB.indexCode = "IPCA";
        ntnB.indexValueType = IndexValueType.MONTHLY_INDEX_NUMBER;
        ntnB.indexPercentage = new BigDecimal("1.00");
        for (LocalDate coupon = LocalDate.of(2026, 5, 15); coupon.isBefore(ntnB.maturityDate); coupon = coupon.plusMonths(6)) {
            ntnB.withEvent(coupon, EventType.INTEREST_PAYMENT);
        }
        return ntnB;
    }

    /** A fixed-rate security that pays 21% a year over calendar days over 360, all at its maturity, 360 days after it starts. */
    public static SecuritySnapshots fixedRateBond() {
        SecuritySnapshots bond = new SecuritySnapshots();
        bond.code = "BOND-271226";
        bond.name = "Bond December 2026";
        bond.modalityCode = "BOND";
        bond.category = Category.FIXED_RATE;
        bond.contractualRateDayCountConvention = DaysOverFixedBase.ACTUAL_360;
        bond.marketRateDayCountConvention = DaysOverFixedBase.ACTUAL_360;
        bond.issueDate = LocalDate.of(2026, 1, 1);
        bond.compoundingStartDate = LocalDate.of(2026, 1, 1);
        bond.maturityDate = LocalDate.of(2026, 12, 27);
        bond.contractualRate = new BigDecimal("0.21");
        return bond;
    }

    /** An NTN-F that pays 10% a year in semiannual coupons, the security of the example of README 2.5.3. */
    public static SecuritySnapshots ntnF2029() {
        SecuritySnapshots ntnF = new SecuritySnapshots();
        ntnF.code = "NTN-F-010129";
        ntnF.name = "NTN-F January 2029";
        ntnF.modalityCode = "NTN-F";
        ntnF.category = Category.FIXED_RATE;
        ntnF.contractualRateDayCountConvention = DaysOverPeriodBase.BUSINESS_SEMIANNUAL;
        ntnF.marketRateDayCountConvention = DaysOverFixedBase.BUSINESS_252;
        ntnF.issueDate = LocalDate.of(2026, 1, 2);
        ntnF.compoundingStartDate = LocalDate.of(2026, 1, 1);
        ntnF.maturityDate = LocalDate.of(2029, 1, 1);
        ntnF.contractualRate = new BigDecimal("0.10");
        for (LocalDate coupon = LocalDate.of(2026, 7, 1); coupon.isBefore(ntnF.maturityDate); coupon = coupon.plusMonths(6)) {
            ntnF.withEvent(coupon, EventType.INTEREST_PAYMENT);
        }
        return ntnF;
    }

    /**
     * The NTN-F maturing on 1 January 2035 of the sample price that the
     * frontend shows on its first page, which pays 10% a year in semiannual
     * coupons.
     */
    public static SecuritySnapshots ntnF2035() {
        SecuritySnapshots ntnF = ntnF2029();
        ntnF.code = "NTN-F-010135";
        ntnF.name = "NTN-F January 2035";
        ntnF.version = 3;
        ntnF.maturityDate = LocalDate.of(2035, 1, 1);
        for (LocalDate coupon = LocalDate.of(2029, 1, 1); coupon.isBefore(ntnF.maturityDate); coupon = coupon.plusMonths(6)) {
            ntnF.withEvent(coupon, EventType.INTEREST_PAYMENT);
        }
        return ntnF;
    }

    /** The LTN maturing on 1 July 2010 of the example of the calculation methodology of the Treasury. */
    public static SecuritySnapshots treasuryLtn2010() {
        SecuritySnapshots ltn = ltn2029();
        ltn.code = "LTN-010710";
        ltn.name = "LTN July 2010";
        ltn.issueDate = LocalDate.of(2008, 1, 2);
        ltn.compoundingStartDate = LocalDate.of(2008, 1, 2);
        ltn.maturityDate = LocalDate.of(2010, 7, 1);
        return ltn;
    }

    /** The NTN-F maturing on 1 January 2014 of the example of the calculation methodology of the Treasury. */
    public static SecuritySnapshots treasuryNtnF2014() {
        SecuritySnapshots ntnF = new SecuritySnapshots();
        ntnF.code = "NTN-F-010114";
        ntnF.name = "NTN-F January 2014";
        ntnF.modalityCode = "NTN-F";
        ntnF.category = Category.FIXED_RATE;
        ntnF.contractualRateDayCountConvention = DaysOverPeriodBase.BUSINESS_SEMIANNUAL;
        ntnF.marketRateDayCountConvention = DaysOverFixedBase.BUSINESS_252;
        ntnF.issueDate = LocalDate.of(2008, 1, 2);
        ntnF.compoundingStartDate = LocalDate.of(2008, 1, 1);
        ntnF.maturityDate = LocalDate.of(2014, 1, 1);
        ntnF.contractualRate = new BigDecimal("0.10");
        for (LocalDate coupon = LocalDate.of(2008, 7, 1); coupon.isBefore(ntnF.maturityDate); coupon = coupon.plusMonths(6)) {
            ntnF.withEvent(coupon, EventType.INTEREST_PAYMENT);
        }
        return ntnF;
    }

    /** A floating-rate security that pays the DI rate alone, its index factor in the rate factor. */
    public static SecuritySnapshots diBill() {
        SecuritySnapshots bill = diDebenture();
        bill.code = "BILL-DI-150729";
        bill.name = "Bill DI July 2029";
        bill.modalityCode = "BILL-DI";
        bill.category = Category.FLOATING_RATE;
        bill.contractualRateDayCountConvention = null;
        bill.contractualRate = null;
        return bill;
    }

    /** A floating-rate security whose monthly index adjusts its face value, and which has no source of interest. */
    public static SecuritySnapshots inflationNote() {
        SecuritySnapshots note = inflationBond();
        note.code = "NOTE-150726";
        note.name = "Inflation note July 2026";
        note.modalityCode = "INFLATION-NOTE";
        note.category = Category.FLOATING_RATE;
        note.contractualRateDayCountConvention = null;
        note.contractualRate = null;
        return note;
    }

    /** An LTN, which has no contractual rate and makes no payment before its maturity. */
    public static SecuritySnapshots ltn2029() {
        SecuritySnapshots ltn = new SecuritySnapshots();
        ltn.code = "LTN-010129";
        ltn.name = "LTN January 2029";
        ltn.modalityCode = "LTN";
        ltn.category = Category.FIXED_RATE;
        ltn.marketRateDayCountConvention = DaysOverFixedBase.BUSINESS_252;
        ltn.issueDate = LocalDate.of(2026, 1, 2);
        ltn.compoundingStartDate = LocalDate.of(2026, 1, 2);
        ltn.maturityDate = LocalDate.of(2029, 1, 1);
        return ltn;
    }

    /**
     * A hybrid security whose monthly index adjusts its face value, with 21%
     * a year over calendar days over 360, from 15 January to 15 July 2026.
     */
    public static SecuritySnapshots inflationBond() {
        SecuritySnapshots bond = new SecuritySnapshots();
        bond.code = "INFLATION-150726";
        bond.name = "Inflation bond July 2026";
        bond.modalityCode = "INFLATION-BOND";
        bond.category = Category.HYBRID;
        bond.indexFactorApplication = IndexFactorApplication.OUTSTANDING_FACE_VALUE;
        bond.contractualRateDayCountConvention = DaysOverFixedBase.ACTUAL_360;
        bond.issueDate = LocalDate.of(2026, 1, 15);
        bond.adjustmentStartDate = LocalDate.of(2026, 1, 15);
        bond.compoundingStartDate = LocalDate.of(2026, 1, 15);
        bond.maturityDate = LocalDate.of(2026, 7, 15);
        bond.contractualRate = new BigDecimal("0.21");
        bond.indexId = IPCA;
        bond.indexCode = "IPCA";
        bond.indexValueType = IndexValueType.MONTHLY_INDEX_NUMBER;
        bond.indexPercentage = new BigDecimal("1.00");
        return bond;
    }

    /** A hybrid debenture that pays the DI rate, its index factor in the rate factor, plus 2% a year over business days over 252. */
    public static SecuritySnapshots diDebenture() {
        SecuritySnapshots debenture = new SecuritySnapshots();
        debenture.code = "DEB-DI-150729";
        debenture.name = "Debenture DI + 2% July 2029";
        debenture.modalityCode = "DEBENTURE-DI";
        debenture.category = Category.HYBRID;
        debenture.indexFactorApplication = IndexFactorApplication.RATE_FACTOR;
        debenture.contractualRateDayCountConvention = DaysOverFixedBase.BUSINESS_252;
        debenture.issueDate = LocalDate.of(2026, 4, 16);
        debenture.compoundingStartDate = LocalDate.of(2026, 4, 16);
        debenture.maturityDate = LocalDate.of(2029, 7, 15);
        debenture.contractualRate = new BigDecimal("0.02");
        debenture.indexId = DI;
        debenture.indexCode = "DI";
        debenture.indexValueType = IndexValueType.DAILY_RATE;
        debenture.indexPercentage = new BigDecimal("1.00");
        return debenture;
    }

    public SecuritySnapshots withId(UUID securityId) {
        this.securityId = securityId;
        return this;
    }

    public SecuritySnapshots named(String name) {
        this.name = name;
        return this;
    }

    public SecuritySnapshots atVersion(int version) {
        this.version = version;
        return this;
    }

    public SecuritySnapshots issuedOn(LocalDate issueDate) {
        this.issueDate = issueDate;
        return this;
    }

    public SecuritySnapshots withInputLimit(Integer inputDecimalPlaces) {
        this.inputDecimalPlaces = inputDecimalPlaces;
        return this;
    }

    public SecuritySnapshots withContractualRate(String contractualRate) {
        this.contractualRate = new BigDecimal(contractualRate);
        return this;
    }

    public SecuritySnapshots withAmortization(LocalDate eventDate, String amortizationFraction, AmortizationBase amortizationBase) {
        this.amortizationBase = amortizationBase;
        events.add(new Event(eventDate, EventType.AMORTIZATION, new BigDecimal(amortizationFraction)));
        return this;
    }

    public SecuritySnapshots cutBy(CutRule intermediateCutRule, Integer intermediateDecimalPlaces, CutRule outputCutRule,
            Integer outputDecimalPlaces) {
        this.intermediateCutRule = intermediateCutRule;
        this.intermediateDecimalPlaces = intermediateDecimalPlaces;
        this.outputCutRule = outputCutRule;
        this.outputDecimalPlaces = outputDecimalPlaces;
        return this;
    }

    public SecuritySnapshots withEvent(LocalDate eventDate, EventType eventType) {
        events.add(new Event(eventDate, eventType, null));
        return this;
    }

    public SecuritySnapshot build() {
        return new SecuritySnapshot(securityId, version, code, name, modalityId, modalityCode, category, indexFactorApplication,
                contractualRate != null, contractualRateDayCountConvention, marketRateDayCountConvention, inputDecimalPlaces,
                intermediateCutRule, intermediateDecimalPlaces, outputCutRule, outputDecimalPlaces, faceValueAtIssue, issueDate,
                adjustmentStartDate, compoundingStartDate, maturityDate, contractualRate, indexId, indexCode, indexValueType,
                indexPercentage, amortizationBase, events);
    }
}
