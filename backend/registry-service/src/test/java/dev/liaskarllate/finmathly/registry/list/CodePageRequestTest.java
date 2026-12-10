package dev.liaskarllate.finmathly.registry.list;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CodePageRequestTest {

    private static String patternOf(String search) {
        return CodePageRequest.of(search, null, 50).codePattern();
    }

    @Test
    void searchesTheCodesThatStartWithTheTextInCapitalLetters() {
        assertThat(patternOf("ntn-b")).isEqualTo("NTN-B%");
    }

    @Test
    void aListWithoutASearchKeepsEveryCode() {
        assertThat(patternOf(null)).isEqualTo("%");
    }

    @Test
    void matchesTheWildcardsAndTheEscapeOfTheTextAsTheyAre() {
        assertThat(patternOf("N_N")).isEqualTo("N\\_N%");
        assertThat(patternOf("100%")).isEqualTo("100\\%%");
        assertThat(patternOf("A\\B")).isEqualTo("A\\\\B%");
    }

    @Test
    void theFirstPageStartsAfterTheEmptyTextWhichComesBeforeEveryCode() {
        assertThat(CodePageRequest.of(null, null, 50).after()).isEmpty();
        assertThat(CodePageRequest.of(null, "LTN", 50).after()).isEqualTo("LTN");
    }
}
