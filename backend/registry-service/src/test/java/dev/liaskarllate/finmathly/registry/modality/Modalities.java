package dev.liaskarllate.finmathly.registry.modality;

/** Modalities of real securities, for the tests. */
public final class Modalities {

    public static final ModalityRules NTN_B_RULES = new ModalityRules(Category.HYBRID,
            IndexFactorApplication.OUTSTANDING_FACE_VALUE, true, DaysOverPeriodBase.BUSINESS_SEMIANNUAL, null,
            8, CutRule.TRUNCATE, 14, CutRule.TRUNCATE, 6, true, false, false);

    public static final ModalityRules LTN_RULES = new ModalityRules(Category.FIXED_RATE, null, false, null,
            DaysOverFixedBase.BUSINESS_252, null, CutRule.TRUNCATE, 14, CutRule.NONE, null, false, false, false);

    private Modalities() {
    }

    public static Modality ntnB() {
        return new Modality("NTN-B", "NTN-B", NTN_B_RULES);
    }

    public static Modality ltn() {
        return new Modality("LTN", "LTN", LTN_RULES);
    }
}
