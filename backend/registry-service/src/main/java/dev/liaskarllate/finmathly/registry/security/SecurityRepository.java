package dev.liaskarllate.finmathly.registry.security;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.lang.Nullable;

import jakarta.persistence.LockModeType;

public interface SecurityRepository extends JpaRepository<Security, UUID> {

    /**
     * Reads a security to change it, and holds its row until the transaction
     * ends, so that a change made at the same time waits and then finds the
     * new version.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select security from Security security where security.id = :id")
    Optional<Security> findToChange(UUID id);

    Optional<Security> findByCode(String code);

    /**
     * Reads the securities whose code matches the pattern and comes after
     * the given code, in the order of their code.
     *
     * @param modalityId the only modality to keep, or null to keep them all
     * @param indexId    the only index to keep, or null to keep them all
     */
    @Query("""
            select new dev.liaskarllate.finmathly.registry.security.SecuritySummary(security.id, security.code,
                security.name, modality.code, security.maturityDate, security.updatedAt, security.updatedBy)
            from Security security join security.modality modality
            where security.code like :codePattern escape '\\' and security.code > :after
              and (:modalityId is null or modality.id = :modalityId)
              and (:indexId is null or security.index.id = :indexId)
            order by security.code
            """)
    List<SecuritySummary> findPage(String codePattern, String after, @Nullable UUID modalityId, @Nullable UUID indexId,
            Limit rowsToRead);
}
