package dev.liaskarllate.finmathly.registry.version;

import java.math.BigInteger;
import java.time.Instant;

/** The condition of a change failed: the record is not at the version that the change expects. */
public class VersionConflictException extends RuntimeException {

    private final BigInteger readVersion;
    private final Integer currentVersion;
    private final String updatedBy;
    private final Instant updatedAt;

    /**
     * @param readVersion    the version that the user read, or null for a record that the user expects not to exist
     * @param currentVersion the stored version, or null for a record that does not exist
     * @param updatedBy      who saved the current version, or null for a record that does not exist
     * @param updatedAt      when the current version was saved, or null for a record that does not exist
     */
    public VersionConflictException(BigInteger readVersion, Integer currentVersion, String updatedBy, Instant updatedAt) {
        super("The change expects " + describe(readVersion) + ", and the record is at " + describe(currentVersion)
                + ". Please read the record again and repeat the change.");
        this.readVersion = readVersion;
        this.currentVersion = currentVersion;
        this.updatedBy = updatedBy;
        this.updatedAt = updatedAt;
    }

    private static String describe(Number version) {
        return version == null ? "no version" : "version " + version;
    }

    public BigInteger getReadVersion() {
        return readVersion;
    }

    public Integer getCurrentVersion() {
        return currentVersion;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
