package dev.liaskarllate.finmathly.registry.list;

import java.util.Locale;

import org.springframework.lang.Nullable;

/**
 * The page that a call asks of a list in the order of the code of its records.
 *
 * @param search the start of the codes to keep, in any case, or an empty text to keep them all
 * @param after  the code after which the page starts, or an empty text, which comes before every code, for the first page
 * @param size   the most records of the page
 */
public record CodePageRequest(String search, String after, int size) {

    public static CodePageRequest of(@Nullable String search, @Nullable String after, int size) {
        return new CodePageRequest(search == null ? "" : search, after == null ? "" : after, size);
    }

    /**
     * Returns the LIKE pattern of the codes that start with the text searched.
     * A code holds no lowercase letter, so the text goes to capital letters.
     * The characters that LIKE reads as wildcards or as the escape are
     * escaped with a backslash, so that each is matched as it is.
     */
    public String codePattern() {
        return search.toUpperCase(Locale.ROOT).replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }
}
