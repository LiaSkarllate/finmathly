package dev.liaskarllate.finmathly.calculation.api;

import org.springframework.lang.Nullable;

public final class Enums {

    private Enums() {
    }

    /**
     * Converts a value between an enumeration of the domain and the one
     * generated from the contract, which name their constants alike. A field
     * that does not apply stays null.
     */
    public static <E extends Enum<E>> E sameName(Class<E> type, @Nullable Enum<?> value) {
        return value == null ? null : Enum.valueOf(type, value.name());
    }
}
