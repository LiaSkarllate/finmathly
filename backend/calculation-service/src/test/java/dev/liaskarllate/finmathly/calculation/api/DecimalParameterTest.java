package dev.liaskarllate.finmathly.calculation.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DecimalParameterTest {

    private final DecimalParameter parameter = new DecimalParameter();

    @Test
    void readsADecimalWithThePlacesItWasWrittenWith() {
        assertThat(parameter.convert("0.142500").toPlainString()).isEqualTo("0.142500");
        assertThat(parameter.convert("-0.05").toPlainString()).isEqualTo("-0.05");
        assertThat(parameter.convert("12").toPlainString()).isEqualTo("12");
    }

    @Test
    void readsADecimalOfTheMostCharactersOfTheContract() {
        String text = "0." + "1".repeat(998);

        assertThat(parameter.convert(text).toPlainString()).isEqualTo(text);
    }

    @Test
    void rejectsADecimalLongerThanTheMostCharactersOfTheContract() {
        String text = "0." + "1".repeat(999);

        assertThatThrownBy(() -> parameter.convert(text)).isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0,1425", "1e3", "+0.1", " 0.1", ".5", "5.", "01.5", "1.000,5", "14.25%", ""})
    void rejectsATextThatIsNotAPlainDecimalNumber(String text) {
        assertThatThrownBy(() -> parameter.convert(text)).isInstanceOf(IllegalArgumentException.class);
    }
}
