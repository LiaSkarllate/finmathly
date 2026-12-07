package dev.liaskarllate.finmathly.registry.version;

import java.math.BigDecimal;

import org.hibernate.type.descriptor.java.BigDecimalJavaType;

/**
 * A decimal with the decimal places that the user typed. Hibernate takes
 * 1000.0 and 1000.00 for the same value and would save neither a change
 * from one to the other nor a new version. Here the places are part of the
 * value, so a change of places alone is a change.
 */
public class DecimalAsTyped extends BigDecimalJavaType {

    @Override
    public boolean areEqual(BigDecimal one, BigDecimal another) {
        return one == another || (one != null && one.equals(another));
    }
}
