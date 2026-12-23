package dev.liaskarllate.finmathly.calculation.security;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import dev.liaskarllate.finmathly.calculation.index.LatestReferenceDateReader;

@Service
public class CalculableSecurityService {

    private final SecuritySnapshotLister securitySnapshots;
    private final LatestReferenceDateReader indexValues;

    public CalculableSecurityService(SecuritySnapshotLister securitySnapshots, LatestReferenceDateReader indexValues) {
        this.securitySnapshots = securitySnapshots;
        this.indexValues = indexValues;
    }

    /**
     * Returns every security whose snapshot has reached the service, in the
     * order of its code, each with the reference date of the latest value
     * held of its index.
     */
    public List<CalculableSecurity> list() {
        // Many securities share an index, so each index is asked once.
        Map<UUID, Optional<LocalDate>> latestReferenceDateByIndex = new HashMap<>();

        return securitySnapshots.findAll().stream()
                .sorted(Comparator.comparing(SecuritySnapshot::code))
                .map(snapshot -> new CalculableSecurity(snapshot, snapshot.indexId() == null ? null
                        : latestReferenceDateByIndex.computeIfAbsent(snapshot.indexId(), indexValues::findLatestReferenceDate).orElse(null)))
                .toList();
    }
}
