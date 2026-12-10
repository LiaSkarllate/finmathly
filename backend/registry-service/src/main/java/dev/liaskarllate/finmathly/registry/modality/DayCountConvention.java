package dev.liaskarllate.finmathly.registry.modality;

import java.util.stream.Stream;

/**
 * A day count convention, with a fixed base or with a period base. The
 * registry service only records which one a modality uses: the calculation
 * service counts the days.
 */
public interface DayCountConvention {

    String name();

    /**
     * Finds the convention with the given name in both enumerations, whose
     * constants never share a name. Fails when no convention has that name.
     */
    static DayCountConvention named(String name) {
        return Stream.<DayCountConvention>concat(Stream.of(DaysOverFixedBase.values()), Stream.of(DaysOverPeriodBase.values()))
                .filter(convention -> convention.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No day count convention is named " + name + "."));
    }
}
