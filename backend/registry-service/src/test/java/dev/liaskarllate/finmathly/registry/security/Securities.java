package dev.liaskarllate.finmathly.registry.security;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import dev.liaskarllate.finmathly.registry.index.Index;
import dev.liaskarllate.finmathly.registry.modality.EventType;
import dev.liaskarllate.finmathly.registry.modality.Modality;

/** Real securities, for the tests. */
public final class Securities {

    private Securities() {
    }

    /** The NTN-B that matures on 15 May 2031, with its ten coupons before maturity. */
    public static SecurityAttributes ntnB2031(Modality ntnB, Index ipca) {
        List<Event> coupons = Stream.iterate(LocalDate.of(2026, 5, 15), date -> date.plusMonths(6)).limit(10)
                .map(date -> new Event(date, EventType.INTEREST_PAYMENT, null))
                .toList();

        return new SecurityAttributes("NTN-B-150531", "NTN-B May 2031", ntnB, new BigDecimal("1000.00"),
                LocalDate.of(2026, 1, 14), LocalDate.of(2025, 11, 15), LocalDate.of(2000, 7, 15),
                LocalDate.of(2031, 5, 15), new BigDecimal("0.06"), ipca, new BigDecimal("1.00"), null,
                new EventSchedule(coupons));
    }
}
