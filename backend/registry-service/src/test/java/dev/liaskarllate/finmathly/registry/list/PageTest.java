package dev.liaskarllate.finmathly.registry.list;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class PageTest {

    @Test
    void readsOneRowMoreThanThePageHolds() {
        assertThat(Page.rowsToRead(50).max()).isEqualTo(51);
    }

    @Test
    void aPageWithAnotherOneAfterItHoldsItsSizeAndTheCursorOfItsLastRecord() {
        Page<String, String> page = Page.of(List.of("LTN", "NTN-B", "NTN-F"), 2, code -> code);

        assertThat(page.items()).containsExactly("LTN", "NTN-B");
        assertThat(page.next()).isEqualTo("NTN-B");
    }

    @Test
    void theLastPageHasNoCursor() {
        Page<String, String> full = Page.of(List.of("LTN", "NTN-B"), 2, code -> code);
        Page<String, String> partial = Page.of(List.of("LTN"), 2, code -> code);
        Page<String, String> empty = Page.of(List.of(), 2, code -> code);

        assertThat(full.items()).containsExactly("LTN", "NTN-B");
        assertThat(full.next()).isNull();
        assertThat(partial.next()).isNull();
        assertThat(empty.items()).isEmpty();
        assertThat(empty.next()).isNull();
    }
}
