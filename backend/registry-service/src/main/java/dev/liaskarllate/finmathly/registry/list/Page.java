package dev.liaskarllate.finmathly.registry.list;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Limit;

/**
 * One page of a list.
 *
 * @param items the records of the page, in the order of the list
 * @param next  the cursor of the next page, or null on the last page
 */
public record Page<T, C>(List<T> items, C next) {

    /** Returns how many rows a page of the given size reads: one more than it holds, which tells whether another page follows. */
    public static Limit rowsToRead(int size) {
        return Limit.of(size + 1);
    }

    /**
     * Cuts a page of the given size out of the rows read for it.
     *
     * @param cursorOf what the next page starts from, such as the code of the last record of this one
     */
    public static <T, C> Page<T, C> of(List<T> rowsRead, int size, Function<T, C> cursorOf) {
        if (rowsRead.size() <= size) {
            return new Page<>(rowsRead, null);
        }

        List<T> items = rowsRead.subList(0, size);
        return new Page<>(items, cursorOf.apply(items.getLast()));
    }
}
