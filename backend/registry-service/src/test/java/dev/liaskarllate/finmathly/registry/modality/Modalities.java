package dev.liaskarllate.finmathly.registry.modality;

/** Modalities of real securities, for the tests. */
public final class Modalities {

    public static final ModalityRules NTN_B_RULES = new ModalityRules(Category.HYBRID,
            IndexFactorApplication.OUTSTANDING_FACE_VALUE, true, DaysOverPeriodBase.BUSINESS_SEMIANNUAL, null,
            8, CutRule.TRUNCATE, 14, CutRule.TRUNCATE, 6, true, false, false);

    public static final ModalityRules LTN_RULES = new ModalityRules(Category.FIXED_RATE, null, false, null,
            DaysOverFixedBase.BUSINESS_252, null, CutRule.TRUNCATE, 14, CutRule.NONE, null, false, false, false);

    public static final ModalityRules NTN_F_RULES = new ModalityRules(Category.FIXED_RATE, null, true,
            DaysOverPeriodBase.BUSINESS_SEMIANNUAL, DaysOverFixedBase.BUSINESS_252, 4, CutRule.ROUND, 9,
            CutRule.TRUNCATE, 6, true, false, false);

    public static final ModalityRules DI_DEBENTURE_RULES = new ModalityRules(Category.HYBRID,
            IndexFactorApplication.RATE_FACTOR, true, DaysOverFixedBase.BUSINESS_252, null, 4, CutRule.ROUND, 8,
            CutRule.TRUNCATE, 6, true, true, true);

    private Modalities() {
    }

    public static Modality ntnB() {
        return new Modality("NTN-B", "NTN-B", NTN_B_RULES);
    }

    public static Modality ltn() {
        return new Modality("LTN", "LTN", LTN_RULES);
    }

    public static Modality ntnF() {
        return new Modality("NTN-F", "NTN-F", NTN_F_RULES);
    }

    /** A debenture that pays the DI rate plus a contractual rate, with every event type allowed. */
    public static Modality diDebenture() {
        return new Modality("DEBENTURE-DI", "Debenture DI + spread", DI_DEBENTURE_RULES);
    }
}
