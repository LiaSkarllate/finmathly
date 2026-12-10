package dev.liaskarllate.finmathly.registry.security;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import dev.liaskarllate.finmathly.registry.outbox.Outbox;

public interface SecurityHistoryRepository extends JpaRepository<SecurityHistory, UUID>, Outbox {

    @Override
    @Query(nativeQuery = true, value = """
            SELECT * FROM security_history WHERE published_at IS NULL
            ORDER BY created_at LIMIT :batch FOR UPDATE SKIP LOCKED
            """)
    List<SecurityHistory> findPendingToPublish(int batch);

    Optional<SecurityHistory> findBySecurityAndVersion(Security security, int version);

    /** Lists the versions of a security, the latest first, without reading their snapshots. */
    @Query("""
            select new dev.liaskarllate.finmathly.registry.security.SecurityVersion(history.version, history.createdBy,
                history.createdAt, history.publishedAt)
            from SecurityHistory history
            where history.security = :security
            order by history.version desc
            """)
    List<SecurityVersion> findVersions(Security security);
}
