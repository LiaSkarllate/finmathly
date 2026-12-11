package dev.liaskarllate.finmathly.calculation.api;

import java.math.BigDecimal;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import dev.liaskarllate.finmathly.calculation.json.DecimalJson;

/**
 * Reads a decimal of the query string by the rule of every decimal of the
 * API: a plain decimal number, with the places it was written with, of at most
 * the characters that the Decimal schema of the contract allows.
 */
@Component
class DecimalParameter implements Converter<String, BigDecimal> {

    // The maxLength of the Decimal schema of the contract.
    private static final int MOST_CHARACTERS = 1000;

    @Override
    public BigDecimal convert(String text) {
        if (text.length() > MOST_CHARACTERS) {
            throw new IllegalArgumentException("The decimal is longer than " + MOST_CHARACTERS + " characters.");
        }
        if (!DecimalJson.isPlainDecimal(text)) {
            throw new IllegalArgumentException("The text is not a plain decimal number: " + text);
        }
        return new BigDecimal(text);
    }
}
