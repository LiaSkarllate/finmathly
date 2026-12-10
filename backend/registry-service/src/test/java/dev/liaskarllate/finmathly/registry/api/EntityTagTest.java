package dev.liaskarllate.finmathly.registry.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.math.BigInteger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EntityTagTest {

    @Test
    void writesAVersionBetweenQuotes() {
        assertThat(EntityTag.of(3)).isEqualTo("\"3\"");
    }

    @Test
    void readsTheVersionOfAnIfMatchHeader() {
        assertThat(EntityTag.readVersionOf("\"3\"")).isEqualTo(BigInteger.valueOf(3));
    }

    @Test
    void readsAVersionLargerThanAnyThatARecordReaches() {
        assertThat(EntityTag.readVersionOf("\"99999999999999999999\"")).isEqualTo(new BigInteger("99999999999999999999"));
    }

    @ParameterizedTest
    @ValueSource(strings = { "*", "\"1\", \"2\"", "W/\"3\"", "3", "\"0\"", "\"03\"", "\"-3\"", "\"\"", "\"", "" })
    void refusesAsMalformedAHeaderThatIsNotOneStrongEntityTag(String ifMatch) {
        assertThatExceptionOfType(InvalidRequestException.class)
                .isThrownBy(() -> EntityTag.readVersionOf(ifMatch))
                .satisfies(invalid -> assertThat(invalid.getInvalid())
                        .isEqualTo(new InvalidRequest("If-Match", InvalidRequest.Reason.FORMAT)));
    }

    @Test
    void refusesAChangeWithoutAnIfMatchHeader() {
        assertThatExceptionOfType(PreconditionRequiredException.class).isThrownBy(() -> EntityTag.readVersionOf(null));
    }
}
