package dev.liaskarllate.finmathly.calculation.snapshot;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/** The two examples of README 4.5.2, copied as they are into the resources of the tests. */
public final class SnapshotExamples {

    private SnapshotExamples() {
    }

    /** The security snapshot of the NTN-B of May 2031, at version 1. */
    public static String securitySnapshot() {
        return example("security-snapshot.json");
    }

    /** The index value snapshot of the IPCA of April 2026, at version 1. */
    public static String indexValueSnapshot() {
        return example("index-value-snapshot.json");
    }

    private static String example(String name) {
        try (InputStream example = SnapshotExamples.class.getResourceAsStream("/snapshots/" + name)) {
            return new String(example.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException unreadable) {
            throw new UncheckedIOException(unreadable);
        }
    }
}
