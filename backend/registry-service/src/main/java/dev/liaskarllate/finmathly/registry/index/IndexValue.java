package dev.liaskarllate.finmathly.registry.index;

import java.math.BigDecimal;
import java.time.LocalDate;

import dev.liaskarllate.finmathly.registry.audit.AuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "index_value")
public class IndexValue extends AuditedEntity {

    // The pair of index and reference date is the key of the value in the
    // calculation service, so a correction never changes either of them.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "index_id", updatable = false)
    private Index index;

    @Column(updatable = false)
    private LocalDate referenceDate;

    private BigDecimal value;

    // JPA would start the version at 0.
    @Version
    private int version = 1;

    protected IndexValue() {
    }

    public IndexValue(Index index, LocalDate referenceDate, BigDecimal value) {
        this.index = index;
        this.referenceDate = referenceDate;
        this.value = value;
    }

    public void correct(BigDecimal value) {
        this.value = value;
    }

    public Index getIndex() {
        return index;
    }

    public LocalDate getReferenceDate() {
        return referenceDate;
    }

    public BigDecimal getValue() {
        return value;
    }

    public int getVersion() {
        return version;
    }
}
