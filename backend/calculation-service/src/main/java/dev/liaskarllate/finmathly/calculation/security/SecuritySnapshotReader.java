package dev.liaskarllate.finmathly.calculation.security;

import java.util.Optional;
import java.util.UUID;

public interface SecuritySnapshotReader {

    /** Returns the latest security snapshot held of the security, if any has arrived. */
    Optional<SecuritySnapshot> find(UUID securityId);
}
