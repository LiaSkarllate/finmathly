package dev.liaskarllate.finmathly.registry.version;

import java.math.BigInteger;

import dev.liaskarllate.finmathly.registry.audit.AuditedEntity;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;

/**
 * A record that a user changes. Its version starts at 1 and grows by 1 with
 * each change saved, so that a change made over an older version is refused.
 */
@MappedSuperclass
public abstract class VersionedEntity extends AuditedEntity {

    // JPA would start the version at 0.
    @Version
    private int version = 1;

    /**
     * Refuses a change made over a version that is no longer the current one,
     * because someone saved the record after the user read it.
     *
     * @param readVersion the version that the user read, which a client may
     *                    send larger than any version that a record reaches
     */
    public void requireVersion(BigInteger readVersion) {
        if (!readVersion.equals(BigInteger.valueOf(version))) {
            throw new VersionConflictException(readVersion, version, getUpdatedBy(), getUpdatedAt());
        }
    }

    public int getVersion() {
        return version;
    }
}
