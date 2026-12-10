package dev.liaskarllate.finmathly.calculation.cut;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.lang.Nullable;

import dev.liaskarllate.finmathly.calculation.rejection.NotCalculableException;

/**
 * The intermediate cut rule of a modality at its decimal places, which cuts
 * every value calculated on the way to a price.
 *
 * @param decimalPlaces null only when the rule is NONE
 */
public record IntermediateCut(CutRule rule, @Nullable Integer decimalPlaces, String modalityCode) {

    public BigDecimal apply(BigDecimal value) {
        return rule.cut(value, decimalPlaces);
    }

    /**
     * Returns the divisor. Rejects one that the rule has cut to zero, because
     * a calculation never answers with a division by zero.
     */
    public BigDecimal requireNotCutToZero(BigDecimal divisor) {
        if (divisor.signum() == 0) {
            Map<String, Object> fields = new HashMap<>();
            fields.put("modalityCode", modalityCode);
            fields.put("intermediateDecimalPlaces", decimalPlaces);

            throw new NotCalculableException("divisor-cut-to-zero",
                    "A value by which the calculation divides becomes 0 once the intermediate cut rule of the modality "
                            + modalityCode + " cuts it at " + decimalPlaces + " decimal places."
                            + " Please move the security to a modality with more intermediate decimal places.",
                    fields);
        }
        return divisor;
    }
}
