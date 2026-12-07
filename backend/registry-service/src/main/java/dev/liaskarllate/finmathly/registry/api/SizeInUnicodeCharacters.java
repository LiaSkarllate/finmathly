package dev.liaskarllate.finmathly.registry.api;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.constraints.Size;

/**
 * Checks the size of a text in Unicode characters, as the contract of the
 * API and the database count it, so that a character outside the basic
 * plane, such as an emoji, counts once. The check that comes with the
 * validation counts it twice. The validation finds this class through the
 * file of its name in META-INF/services.
 */
public class SizeInUnicodeCharacters implements ConstraintValidator<Size, String> {

    private int min;
    private int max;

    @Override
    public void initialize(Size size) {
        this.min = size.min();
        this.max = size.max();
    }

    /** A text that is absent has no size to check: a required field has its own check. */
    @Override
    public boolean isValid(String text, ConstraintValidatorContext context) {
        if (text == null) {
            return true;
        }
        int characters = text.codePointCount(0, text.length());

        return characters >= min && characters <= max;
    }
}
