package dev.liaskarllate.finmathly.calculation.security;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Security snapshots kept in memory, for the tests of the calculation (README 5.5.1). */
public class InMemorySecuritySnapshotReader implements SecuritySnapshotReader {

    private final Map<UUID, SecuritySnapshot> snapshots;

    public InMemorySecuritySnapshotReader(Map<UUID, SecuritySnapshot> snapshots) {
        this.snapshots = new HashMap<>(snapshots);
    }

    public static InMemorySecuritySnapshotReader holding(SecuritySnapshot... snapshots) {
        Map<UUID, SecuritySnapshot> byId = new HashMap<>();
        List.of(snapshots).forEach(snapshot -> byId.put(snapshot.securityId(), snapshot));
        return new InMemorySecuritySnapshotReader(byId);
    }

    @Override
    public Optional<SecuritySnapshot> find(UUID securityId) {
        return Optional.ofNullable(snapshots.get(securityId));
    }
}
