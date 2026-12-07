package dev.liaskarllate.finmathly.calculation.schedule;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

import dev.liaskarllate.finmathly.calculation.cut.IntermediateCut;
import dev.liaskarllate.finmathly.calculation.security.AmortizationBase;
import dev.liaskarllate.finmathly.calculation.security.Event;
import dev.liaskarllate.finmathly.calculation.security.EventType;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshot;

/** Processes the events of a security in date order, which gives its payments and the state after each event. */
public final class PaymentSchedule {

    // On one date, the interest event comes first, so that an amortization of that date keeps no interest.
    private static final Comparator<Event> PROCESSING_ORDER = Comparator.comparing(Event::eventDate)
            .thenComparing(event -> !event.endsAnInterestPeriod());

    private final SecuritySnapshot snapshot;
    private final SecurityFactors factors;
    private final IntermediateCut cut;
    private final List<Event> events;

    public PaymentSchedule(SecuritySnapshot snapshot, SecurityFactors factors) {
        this.snapshot = snapshot;
        this.factors = factors;
        this.cut = snapshot.intermediateCut();
        this.events = snapshot.events().stream().sorted(PROCESSING_ORDER).toList();
    }

    /**
     * Returns the state after the events up to the date, those of the date
     * included. Rejects what an event or a factor rejects.
     */
    public PaymentScheduleState stateOn(LocalDate date) {
        PaymentScheduleState state = stateAtCompoundingStart();
        for (Event event : events) {
            if (event.eventDate().isAfter(date)) {
                break;
            }
            state = state.apply(event, contextOn(event.eventDate(), state));
        }
        return state;
    }

    /**
     * Returns the payments after the date, each under its payment date, the
     * payment at maturity included. A date on which no event pays, which
     * has only an interest capitalization, is not among them. Rejects what
     * an event or a factor rejects.
     */
    public SortedMap<LocalDate, BigDecimal> paymentsAfter(LocalDate date) {
        SortedMap<LocalDate, BigDecimal> payments = new TreeMap<>();
        PaymentScheduleState state = stateAtCompoundingStart();
        for (Event event : events) {
            state = state.apply(event, contextOn(event.eventDate(), state));
            if (event.eventDate().isAfter(date) && event.pays()) {
                payments.merge(event.eventDate(), state.payment(), (total, payment) -> total.add(payment, MathContext.DECIMAL128));
            }
        }
        payments.put(snapshot.maturityDate(), paymentAtMaturity(state));
        return payments;
    }

    /** Returns what an event on the date needs from outside the state before it. */
    public EventContext contextOn(LocalDate date, PaymentScheduleState state) {
        LocalDate periodStart = state.interestPeriodStart();
        LocalDate periodEnd = interestPeriodEnd(periodStart);
        BigDecimal compoundingFactor = factors.compoundingFactor(periodStart, date, periodEnd);
        BigDecimal adjustmentFactor = factors.adjustmentFactor(date);
        BigDecimal amortizationBaseValue = snapshot.amortizationBase() == AmortizationBase.FACE_VALUE_AT_ISSUE
                ? snapshot.faceValueAtIssue()
                : state.outstandingFaceValue();

        return new EventContext(compoundingFactor, adjustmentFactor,
                keptInterestGrowth(state, periodEnd, compoundingFactor, adjustmentFactor), amortizationBaseValue, cut);
    }

    /** Returns the end of the interest period that starts on the date: the next interest event, or the maturity date. */
    public LocalDate interestPeriodEnd(LocalDate periodStart) {
        return events.stream()
                .filter(event -> event.endsAnInterestPeriod() && event.eventDate().isAfter(periodStart))
                .map(Event::eventDate)
                .findFirst()
                .orElse(snapshot.maturityDate());
    }

    private PaymentScheduleState stateAtCompoundingStart() {
        return PaymentScheduleState.atCompoundingStart(cut.apply(snapshot.faceValueAtIssue()), snapshot.compoundingStartDate());
    }

    // The two implicit events of the maturity date: an interest payment, and
    // the final amortization, which repays the adjusted face value that remains.
    private BigDecimal paymentAtMaturity(PaymentScheduleState stateBeforeMaturity) {
        LocalDate maturityDate = snapshot.maturityDate();
        EventContext context = contextOn(maturityDate, stateBeforeMaturity);
        PaymentScheduleState paid = stateBeforeMaturity.apply(new Event(maturityDate, EventType.INTEREST_PAYMENT, null), context);

        return paid.payment().add(paid.adjustedFaceValue(context), MathContext.DECIMAL128);
    }

    // The kept interest grows like the rest of the debt: by the growth of
    // the compounding factor and of the adjustment factor since the date on
    // which the state keeps it.
    private BigDecimal keptInterestGrowth(PaymentScheduleState state, LocalDate periodEnd, BigDecimal compoundingFactor,
            BigDecimal adjustmentFactor) {
        if (state.keptInterestOnItsDate().signum() == 0) {
            return BigDecimal.ONE;
        }
        LocalDate keptOn = state.keptInterestDate();
        BigDecimal compoundingFactorThen = cut.requireNotCutToZero(factors.compoundingFactor(state.interestPeriodStart(), keptOn, periodEnd));
        BigDecimal adjustmentFactorThen = cut.requireNotCutToZero(factors.adjustmentFactor(keptOn));
        BigDecimal compoundingGrowth = cut.apply(compoundingFactor.divide(compoundingFactorThen, MathContext.DECIMAL128));
        BigDecimal adjustmentGrowth = cut.apply(adjustmentFactor.divide(adjustmentFactorThen, MathContext.DECIMAL128));

        return cut.apply(compoundingGrowth.multiply(adjustmentGrowth, MathContext.DECIMAL128));
    }
}
