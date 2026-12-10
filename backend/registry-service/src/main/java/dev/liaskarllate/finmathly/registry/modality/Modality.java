package dev.liaskarllate.finmathly.registry.modality;

import dev.liaskarllate.finmathly.registry.audit.AuditedEntity;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "modality")
public class Modality extends AuditedEntity {

    private String code;
    private String name;

    @Enumerated(EnumType.STRING)
    private Category category;

    @Enumerated(EnumType.STRING)
    private IndexFactorApplication indexFactorApplication;

    private boolean hasContractualRate;

    @Convert(converter = DayCountConventionConverter.class)
    private DayCountConvention contractualRateDayCountConvention;

    @Enumerated(EnumType.STRING)
    private DaysOverFixedBase marketRateDayCountConvention;

    private Integer inputDecimalPlaces;

    @Enumerated(EnumType.STRING)
    private CutRule intermediateCutRule;

    private Integer intermediateDecimalPlaces;

    @Enumerated(EnumType.STRING)
    private CutRule outputCutRule;

    private Integer outputDecimalPlaces;
    private boolean allowsInterestPayment;
    private boolean allowsAmortization;
    private boolean allowsInterestCapitalization;

    // JPA would start the version at 0.
    @Version
    private int version = 1;

    protected Modality() {
    }

    public Modality(String code, String name, ModalityRules rules) {
        replace(code, name, rules);
    }

    /** Replaces everything that a user registers in a modality. */
    public void replace(String code, String name, ModalityRules rules) {
        this.code = code;
        this.name = name;
        this.category = rules.category();
        this.indexFactorApplication = rules.indexFactorApplication();
        this.hasContractualRate = rules.hasContractualRate();
        this.contractualRateDayCountConvention = rules.contractualRateDayCountConvention();
        this.marketRateDayCountConvention = rules.marketRateDayCountConvention();
        this.inputDecimalPlaces = rules.inputDecimalPlaces();
        this.intermediateCutRule = rules.intermediateCutRule();
        this.intermediateDecimalPlaces = rules.intermediateDecimalPlaces();
        this.outputCutRule = rules.outputCutRule();
        this.outputDecimalPlaces = rules.outputDecimalPlaces();
        this.allowsInterestPayment = rules.allowsInterestPayment();
        this.allowsAmortization = rules.allowsAmortization();
        this.allowsInterestCapitalization = rules.allowsInterestCapitalization();
    }

    public boolean allows(EventType type) {
        return switch (type) {
            case INTEREST_PAYMENT -> allowsInterestPayment;
            case AMORTIZATION -> allowsAmortization;
            case INTEREST_CAPITALIZATION -> allowsInterestCapitalization;
        };
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public ModalityRules getRules() {
        return new ModalityRules(category, indexFactorApplication, hasContractualRate,
                contractualRateDayCountConvention, marketRateDayCountConvention, inputDecimalPlaces,
                intermediateCutRule, intermediateDecimalPlaces, outputCutRule, outputDecimalPlaces,
                allowsInterestPayment, allowsAmortization, allowsInterestCapitalization);
    }

    public int getVersion() {
        return version;
    }
}
