package dev.liaskarllate.finmathly.registry.security;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import dev.liaskarllate.finmathly.registry.audit.AuditedEntity;
import dev.liaskarllate.finmathly.registry.index.Index;
import dev.liaskarllate.finmathly.registry.modality.Modality;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "security")
public class Security extends AuditedEntity {

    private String code;
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "modality_id")
    private Modality modality;

    private BigDecimal faceValueAtIssue;
    private LocalDate issueDate;
    private LocalDate compoundingStartDate;
    private LocalDate adjustmentStartDate;
    private LocalDate maturityDate;
    private BigDecimal contractualRate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "index_id")
    private Index index;

    private BigDecimal indexPercentage;

    @Enumerated(EnumType.STRING)
    private AmortizationBase amortizationBase;

    @OneToMany(mappedBy = "security", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("eventDate, eventType")
    private List<Event> events = new ArrayList<>();

    // JPA would start the version at 0. The version also counts the changes
    // of the event schedule, which is versioned together with the security.
    @Version
    private int version = 1;

    protected Security() {
    }

    public Security(SecurityAttributes attributes) {
        this.code = attributes.code();
        this.name = attributes.name();
        this.modality = attributes.modality();
        this.faceValueAtIssue = attributes.faceValueAtIssue();
        this.issueDate = attributes.issueDate();
        this.compoundingStartDate = attributes.compoundingStartDate();
        this.adjustmentStartDate = attributes.adjustmentStartDate();
        this.maturityDate = attributes.maturityDate();
        this.contractualRate = attributes.contractualRate();
        this.index = attributes.index();
        this.indexPercentage = attributes.indexPercentage();
        this.amortizationBase = attributes.amortizationBase();
        attributes.eventSchedule().events().forEach(this::schedule);
    }

    private void schedule(Event event) {
        event.scheduleIn(this);
        events.add(event);
    }

    public SecurityAttributes getAttributes() {
        return new SecurityAttributes(code, name, modality, faceValueAtIssue, issueDate, compoundingStartDate,
                adjustmentStartDate, maturityDate, contractualRate, index, indexPercentage, amortizationBase,
                new EventSchedule(events));
    }

    public int getVersion() {
        return version;
    }
}
