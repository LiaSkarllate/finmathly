package dev.liaskarllate.finmathly.registry.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import tools.jackson.databind.exc.InvalidFormatException;
import tools.jackson.databind.exc.MismatchedInputException;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

class DecimalJsonTest {

    private final JsonMapper json = JsonMapper.builder()
            .addModule(new SimpleModule()
                    .addDeserializer(BigDecimal.class, new DecimalJson.Reader())
                    .addSerializer(BigDecimal.class, new DecimalJson.Writer()))
            .build();

    @Test
    void readsADecimalFromAStringWithThePlacesItWasWrittenWith() {
        assertThat(json.readValue("\"0.060\"", BigDecimal.class)).isEqualTo(new BigDecimal("0.060"));
        assertThat(json.readValue("\"-1000\"", BigDecimal.class)).isEqualTo(new BigDecimal("-1000"));
    }

    @Test
    void rejectsADecimalWrittenAsAJsonNumberWhichMayHaveLostDigits() {
        assertThatThrownBy(() -> json.readValue("0.06", BigDecimal.class))
                .isInstanceOf(MismatchedInputException.class)
                .isNotInstanceOf(InvalidFormatException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = { "1,5", "1e3", "+1", ".5", "1.", "01", " 1", "1\n", "", "NaN" })
    void rejectsAStringThatIsNotAPlainDecimalNumber(String text) {
        assertThatThrownBy(() -> json.readValue(json.writeValueAsString(text), BigDecimal.class))
                .isInstanceOf(InvalidFormatException.class);
    }

    @Test
    void rejectsADecimalLongerThanAJsonNumberMayBe() {
        assertThat(json.readValue('"' + "9".repeat(1000) + '"', BigDecimal.class)).hasScaleOf(0);
        assertThatThrownBy(() -> json.readValue('"' + "9".repeat(1001) + '"', BigDecimal.class))
                .isInstanceOf(InvalidFormatException.class);
    }

    @Test
    void writesADecimalAsAStringWithEveryPlaceAndNoExponent() {
        assertThat(json.writeValueAsString(new BigDecimal("1004.570000"))).isEqualTo("\"1004.570000\"");
        assertThat(json.writeValueAsString(new BigDecimal("1E+3"))).isEqualTo("\"1000\"");
    }
}
