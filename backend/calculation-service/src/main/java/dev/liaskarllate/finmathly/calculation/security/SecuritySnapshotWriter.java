package dev.liaskarllate.finmathly.calculation.security;

public interface SecuritySnapshotWriter {

    /**
     * Writes the snapshot only if none of its security is stored or its
     * version is higher than the stored one. An older or a repeated snapshot
     * is discarded, and that is no error.
     */
    void saveIfNewer(SecuritySnapshot snapshot);
}
