package dev.liaskarllate.finmathly.registry.index;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;

public interface IndexRepository extends JpaRepository<Index, UUID> {

    /**
     * Reads an index to change or delete it, and holds its row until the
     * transaction ends, so that no value is added to it and no security takes
     * it in the meantime. PostgreSQL takes the lock with FOR NO KEY UPDATE.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select index from Index index where index.id = :id")
    Optional<Index> findToChange(UUID id);

    /**
     * Reads an index to add a value to it, or to create or move a security
     * under it, and holds its row until the transaction ends, so that no one
     * changes or deletes the index in the meantime. PostgreSQL takes the
     * lock with FOR SHARE, which lets other values and securities in at the
     * same time.
     */
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select index from Index index where index.id = :id")
    Optional<Index> findToReferTo(UUID id);

    Optional<Index> findByCode(String code);

    /** Tells whether a value or a security refers to the index, which then can be neither changed nor deleted. */
    @Query("""
            select count(index) > 0 from Index index
            where index = :index
              and (exists (select 1 from IndexValue indexValue where indexValue.index = index)
                or exists (select 1 from Security security where security.index = index))
            """)
    boolean isLocked(Index index);

    @Query("select max(indexValue.referenceDate) from IndexValue indexValue where indexValue.index = :index")
    Optional<LocalDate> findLatestReferenceDate(Index index);

    /**
     * Reads the indexes whose code matches the pattern and comes after the
     * given code, in the order of their code.
     */
    @Query("""
            select new dev.liaskarllate.finmathly.registry.index.IndexWithLatestReferenceDate(index,
                (select max(indexValue.referenceDate) from IndexValue indexValue where indexValue.index = index))
            from Index index
            where index.code like :codePattern escape '\\' and index.code > :after
            order by index.code
            """)
    List<IndexWithLatestReferenceDate> findPage(String codePattern, String after, Limit rowsToRead);
}
