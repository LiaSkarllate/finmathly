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
