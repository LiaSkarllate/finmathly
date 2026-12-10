package dev.liaskarllate.finmathly.registry.modality;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;

public interface ModalityRepository extends JpaRepository<Modality, UUID> {

    /**
     * Reads a modality to change or delete it, and holds its row until the
     * transaction ends, so that no security is created under it or moved to
     * it in the meantime. PostgreSQL takes the lock with FOR NO KEY UPDATE.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select modality from Modality modality where modality.id = :id")
    Optional<Modality> findToChange(UUID id);

    /**
     * Reads a modality to create a security under it or to move one to it,
     * and holds its row until the transaction ends, so that no one changes
     * or deletes the modality in the meantime. PostgreSQL takes the lock
     * with FOR SHARE, which lets other securities in at the same time.
     */
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select modality from Modality modality where modality.id = :id")
    Optional<Modality> findToReferTo(UUID id);

    Optional<Modality> findByCode(String code);

    /** Tells whether a security refers to the modality, which then can be neither changed nor deleted. */
    @Query("""
            select count(modality) > 0 from Modality modality
            where modality = :modality and exists (select 1 from Security security where security.modality = modality)
            """)
    boolean isLocked(Modality modality);

    /**
     * Reads the modalities whose code matches the pattern and comes after the
     * given code, in the order of their code.
     */
    @Query("""
            select modality from Modality modality
            where modality.code like :codePattern escape '\\' and modality.code > :after
            order by modality.code
            """)
    List<Modality> findPage(String codePattern, String after, Limit rowsToRead);
}
