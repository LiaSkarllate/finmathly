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

public interface IndexValueRepository extends JpaRepository<IndexValue, UUID> {

    Optional<IndexValue> findByIndexAndReferenceDate(Index index, LocalDate referenceDate);

    /**
     * Reads the value of an index on a reference date to correct it, and
     * holds its row until the transaction ends, so that a correction made at
     * the same time waits and then finds the new version.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select indexValue from IndexValue indexValue
            where indexValue.index = :index and indexValue.referenceDate = :referenceDate
            """)
    Optional<IndexValue> findToCorrect(Index index, LocalDate referenceDate);

    /** Reads the values of an index before a reference date, from the most recent one backwards. */
    @Query("""
            select indexValue from IndexValue indexValue
            where indexValue.index = :index and indexValue.referenceDate < :before
            order by indexValue.referenceDate desc
            """)
    List<IndexValue> findPage(Index index, LocalDate before, Limit rowsToRead);
}
