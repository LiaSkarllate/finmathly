package dev.liaskarllate.finmathly.registry.security;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dev.liaskarllate.finmathly.registry.index.Index;
import dev.liaskarllate.finmathly.registry.modality.EventType;
import dev.liaskarllate.finmathly.registry.modality.Modality;
import dev.liaskarllate.finmathly.registry.version.VersionedEntity;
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

@Entity
@Table(name = "security")
public class Security extends VersionedEntity {

    private String code;
    private String name;

    // A security is read whole, with its modality, its index and its event
    // schedule, because its attributes check themselves against the rules of
    // the modality, also after the session that read the security has ended.
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "modality_id")
    private Modality modality;

    private BigDecimal faceValueAtIssue;
    private LocalDate issueDate;
    private LocalDate compoundingStartDate;
    private LocalDate adjustmentStartDate;
    private LocalDate maturityDate;
    private BigDecimal contractualRate;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "index_id")
    private Index index;

    private BigDecimal indexPercentage;

    @Enumerated(EnumType.STRING)
    private AmortizationBase amortizationBase;

    // The version of the security also counts the changes of its event
    // schedule, which is versioned together with it.
    @OneToMany(mappedBy = "security", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("eventDate, eventType")
    private List<Event> events = new ArrayList<>();

    protected Security() {
    }

    public Security(SecurityAttributes attributes) {
        replace(attributes);
    }

    /**
     * Replaces everything that a user registers in a security, its event
     * schedule included. Each decimal takes the decimal places that the user
     * typed, even when its number stays the same.
     *
     * @return whether the event schedule changed, which JPA does not count
     *         as a change of the security
     */
    public boolean replace(SecurityAttributes attributes) {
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
        return replaceEvents(attributes.eventSchedule().events());
    }

    // An event that the new schedule keeps, by its date and its type, stays
    // the row that it was: the table holds one event of each type on a date,
    // and Hibernate inserts the new rows before it deletes the old ones.
    private boolean replaceEvents(List<Event> scheduled) {
        Map<Map.Entry<LocalDate, EventType>, Event> stored = new HashMap<>();
        events.forEach(event -> stored.put(event.dateAndType(), event));

        boolean changed = false;
        for (Event event : scheduled) {
            Event kept = stored.remove(event.dateAndType());
            if (kept == null) {
                schedule(event);
                changed = true;
            } else {
                changed |= kept.takeTheAmortizationFractionOf(event);
            }
        }
        return events.removeAll(stored.values()) || changed;
    }

    private void schedule(Event event) {
        event.scheduleIn(this);
        events.add(event);
    }

    public String getCode() {
        return code;
    }

    public SecurityAttributes getAttributes() {
        return new SecurityAttributes(code, name, modality, faceValueAtIssue, issueDate, compoundingStartDate,
                adjustmentStartDate, maturityDate, contractualRate, index, indexPercentage, amortizationBase,
                new EventSchedule(events));
    }
}
