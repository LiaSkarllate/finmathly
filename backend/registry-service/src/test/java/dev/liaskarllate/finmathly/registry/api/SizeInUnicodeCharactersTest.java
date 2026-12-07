package dev.liaskarllate.finmathly.registry.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Size;

class SizeInUnicodeCharactersTest {

    private static final String EMOJI = "😀";

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private record Named(@Size(min = 1, max = 3) String name) {
    }

    private record Listed(@Size(max = 2) List<String> items) {
    }

    @Test
    void aCharacterOutsideTheBasicPlaneCountsOnce() {
        assertThat(validator.validate(new Named(EMOJI.repeat(3)))).isEmpty();
        assertThat(validator.validate(new Named(EMOJI.repeat(4)))).hasSize(1);
    }

    @Test
    void aTextOfPlainLettersCountsEachLetter() {
        assertThat(validator.validate(new Named("NTN"))).isEmpty();
        assertThat(validator.validate(new Named("NTNB"))).hasSize(1);
        assertThat(validator.validate(new Named(""))).hasSize(1);
    }

    @Test
    void aTextThatIsAbsentIsLeftToTheCheckOfRequiredFields() {
        assertThat(validator.validate(new Named(null))).isEmpty();
    }

    @Test
    void theSizeOfAListStillCountsItsItems() {
        assertThat(validator.validate(new Listed(List.of("a", "b")))).isEmpty();
        assertThat(validator.validate(new Listed(List.of("a", "b", "c")))).hasSize(1);
    }
}
