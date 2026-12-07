package dev.liaskarllate.finmathly.registry.index;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import dev.liaskarllate.finmathly.registry.api.RecordNotFoundException;
import dev.liaskarllate.finmathly.registry.list.Page;
import tools.jackson.databind.json.JsonMapper;

@Service
public class IndexValueService {

    // A reference date is never after today, so every value comes before this date.
    private static final LocalDate AFTER_EVERY_VALUE = LocalDate.of(9999, 12, 31);

    private final IndexRepository indexes;
    private final IndexValueRepository indexValues;
    private final IndexValueHistoryRepository history;
    private final JsonMapper json;
    private final Clock clock;
    private final TransactionOperations transaction;

    IndexValueService(IndexRepository indexes, IndexValueRepository indexValues, IndexValueHistoryRepository history,
            JsonMapper json, Clock clock, TransactionOperations transaction) {
        this.indexes = indexes;
        this.indexValues = indexValues;
        this.history = history;
        this.json = json;
        this.clock = clock;
        this.transaction = transaction;
    }

    /**
     * Reads one page of the values of an index, from the most recent
     * reference date backwards.
     *
     * @param referenceDate the only reference date to keep, or null to keep them all
     * @param before        the reference date before which the page starts, or null for the first page
     */
    @Transactional(readOnly = true)
    public Page<IndexValue, LocalDate> list(UUID indexId, @Nullable LocalDate referenceDate, @Nullable LocalDate before,
            int size) {
        Index index = indexOf(indexId);
        if (referenceDate != null) {
            return new Page<>(indexValues.findByIndexAndReferenceDate(index, referenceDate).stream().toList(), null);
        }

        List<IndexValue> rowsRead = indexValues.findPage(index, before == null ? AFTER_EVERY_VALUE : before,
                Page.rowsToRead(size));
        return Page.of(rowsRead, size, IndexValue::getReferenceDate);
    }

    @Transactional(readOnly = true)
    public IndexValue find(UUID indexId, LocalDate referenceDate) {
        Index index = indexOf(indexId);

        return indexValues.findByIndexAndReferenceDate(index, referenceDate)
                .orElseThrow(() -> new RecordNotFoundException("The index " + index.getCode() + " has no value for the"
                        + " reference date " + referenceDate + ". Please check the date, or add the value."));
    }

    /** Returns every version of the value of an index on a reference date, the latest first. */
    @Transactional(readOnly = true)
    public List<IndexValueVersion> versionsOf(UUID indexId, LocalDate referenceDate) {
        return history.findByIndexValueOrderByVersionDesc(find(indexId, referenceDate)).stream()
                .map(row -> IndexValueVersion.of(row, json.readValue(row.getSnapshot(), IndexValueSnapshot.class)))
                .toList();
    }

    /**
     * Adds the value of an index for a reference date, or corrects the one
     * stored, when the condition of the call holds. Each new version of the
     * value enters its history, with its index value snapshot, in the same
     * transaction. A correction with the value already stored saves nothing
     * and keeps the version.
     */
    public IndexValue put(UUID indexId, LocalDate referenceDate, BigDecimal value, IndexValueCondition condition) {
        try {
            return transaction.execute(status -> putInTransaction(indexId, referenceDate, value, condition));
        } catch (DataIntegrityViolationException refused) {
            // Two calls may add the value of the same date at once, and the
            // database keeps only the first. The other then fails its condition.
            transaction.executeWithoutResult(
                    status -> condition.requireMetBy(indexValues.findByIndexAndReferenceDate(indexOf(indexId), referenceDate)));
            throw refused;
        }
    }

    private IndexValue putInTransaction(UUID indexId, LocalDate referenceDate, BigDecimal value,
            IndexValueCondition condition) {
        // The row of the index is held until the transaction ends, so that no
        // one changes or deletes the index while a value is added to it.
        Index index = indexes.findToReferTo(indexId).orElseThrow(() -> new RecordNotFoundException("index", indexId));
        Optional<IndexValue> stored = indexValues.findToCorrect(index, referenceDate);
        condition.requireMetBy(stored);

        // A date without a value counts as version 0, so the value added is a new version.
        int storedVersion = stored.map(IndexValue::getVersion).orElse(0);
        IndexValue indexValue;
        if (stored.isPresent()) {
            indexValue = stored.get();
            indexValue.correct(value);
        } else {
            indexValue = new IndexValue(index, referenceDate, value, clock);
        }

        // The version rises only when the flush saves a change, so it is read after the flush.
        indexValue = indexValues.saveAndFlush(indexValue);
        if (indexValue.getVersion() > storedVersion) {
            history.save(new IndexValueHistory(indexValue, json.writeValueAsString(IndexValueSnapshot.of(indexValue))));
        }
        return indexValue;
    }

    private Index indexOf(UUID indexId) {
        return indexes.findById(indexId).orElseThrow(() -> new RecordNotFoundException("index", indexId));
    }
}
