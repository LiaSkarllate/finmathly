package dev.liaskarllate.finmathly.registry.index;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;

import dev.liaskarllate.finmathly.registry.audit.AuditedEntity;
import dev.liaskarllate.finmathly.registry.calendar.BusinessDays;
import dev.liaskarllate.finmathly.registry.rule.BrokenRuleException;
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

    // An index value is published in Brazil, so "today" is the day in Brasília.
    private static final ZoneId BRASILIA = ZoneId.of("America/Sao_Paulo");
    private static final BigDecimal MINUS_ONE = BigDecimal.ONE.negate();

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

    /**
     * Creates the value of an index for a reference date. Rejects a reference
     * date that the index value type of the index does not accept, one whose
     * value cannot be published yet on the day of the clock in Brasília, and
     * a value outside the range of that type.
     */
    public IndexValue(Index index, LocalDate referenceDate, BigDecimal value, Clock clock) {
        this.index = index;
        this.referenceDate = referenceDate;
        requireReferenceDateOfTheValueType();
        requireReferenceDateAlreadyPublishable(LocalDate.now(clock.withZone(BRASILIA)));
        correct(value);
    }

    /** Replaces the value. Rejects a value outside the range of the index value type of the index. */
    public void correct(BigDecimal value) {
        boolean inRange = switch (index.getValueType()) {
            case MONTHLY_INDEX_NUMBER -> value.signum() > 0;
            case DAILY_RATE -> value.compareTo(MINUS_ONE) > 0;
        };

        if (!inRange) {
            throw new BrokenRuleException("index-value-out-of-range",
                    "The value " + value.toPlainString() + " is out of range for " + index.getCode()
                            + ". A monthly index number is greater than 0, and a daily rate is greater than -1."
                            + " Please type a greater value.",
                    Map.of("indexCode", index.getCode(), "valueType", index.getValueType()));
        }

        this.value = value;
    }

    // Each switch gives a value, so the compiler refuses an index value type without its rule.
    private void requireReferenceDateOfTheValueType() {
        boolean ofTheValueType = switch (index.getValueType()) {
            case MONTHLY_INDEX_NUMBER -> referenceDate.getDayOfMonth() == 1;
            case DAILY_RATE -> BusinessDays.NATIONAL.include(referenceDate);
        };

        if (!ofTheValueType) {
            throw switch (index.getValueType()) {
                case MONTHLY_INDEX_NUMBER -> new BrokenRuleException("reference-date-not-first-of-month",
                        referenceDate + " is not the first day of a month, and " + index.getCode()
                                + " has one value a month. Please use the first day of the month of the value.",
                        Map.of("referenceDate", referenceDate, "indexCode", index.getCode()));
                case DAILY_RATE -> new BrokenRuleException("reference-date-not-business-day",
                        referenceDate + " is not a business day, and " + index.getCode()
                                + " has one value per business day. Please use the date of a business day.",
                        Map.of("referenceDate", referenceDate, "indexCode", index.getCode()));
            };
        }
    }

    private void requireReferenceDateAlreadyPublishable(LocalDate today) {
        LocalDate latestAllowedReferenceDate = switch (index.getValueType()) {
            case MONTHLY_INDEX_NUMBER -> today.withDayOfMonth(1).minusMonths(1);
            case DAILY_RATE -> today;
        };

        if (referenceDate.isAfter(latestAllowedReferenceDate)) {
            throw new BrokenRuleException("reference-date-in-future",
                    "The " + index.getCode() + " value for " + referenceDate + " cannot be published yet."
                            + " A daily rate is for a day up to today, and a monthly index number for a month before the current one."
                            + " Please use a reference date up to " + latestAllowedReferenceDate + ".",
                    Map.of("referenceDate", referenceDate, "indexCode", index.getCode(),
                            "latestAllowedReferenceDate", latestAllowedReferenceDate));
        }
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
