package dev.liaskarllate.finmathly.calculation.cut;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.lang.Nullable;

public enum CutRule {
    ROUND, TRUNCATE, NONE;

    /**
     * Cuts the value at the decimal places and completes it with zeros, so
     * that it carries all the places of the rule. Rounding breaks a tie away
     * from zero. NONE returns the value as it is, with the places it has.
     *
     * @param decimalPlaces the places of the rule, null only for NONE
     */
    public BigDecimal cut(BigDecimal value, @Nullable Integer decimalPlaces) {
        return switch (this) {
            case ROUND -> value.setScale(decimalPlaces, RoundingMode.HALF_UP);
            case TRUNCATE -> value.setScale(decimalPlaces, RoundingMode.DOWN);
            case NONE -> value;
        };
    }
}
