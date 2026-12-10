package dev.liaskarllate.finmathly.registry.index;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import dev.liaskarllate.finmathly.registry.api.RecordNotFoundException;
import dev.liaskarllate.finmathly.registry.list.CodePageRequest;
import dev.liaskarllate.finmathly.registry.list.Page;
import dev.liaskarllate.finmathly.registry.rule.ConflictException;
import dev.liaskarllate.finmathly.registry.rule.UniqueCode;

@Service
public class IndexService {

    private final IndexRepository indexes;
    private final UniqueCode uniqueCode;

    IndexService(IndexRepository indexes, TransactionOperations transaction) {
        this.indexes = indexes;
        this.uniqueCode = new UniqueCode("index", indexes::findByCode, transaction);
    }

    @Transactional(readOnly = true)
    public IndexDetails find(UUID id) {
        return detailsOf(indexes.findById(id).orElseThrow(() -> new RecordNotFoundException("index", id)));
    }

    @Transactional(readOnly = true)
    public Page<IndexWithLatestReferenceDate, String> list(CodePageRequest request) {
        List<IndexWithLatestReferenceDate> rowsRead = indexes.findPage(request.codePattern(), request.after(),
                Page.rowsToRead(request.size()));

        return Page.of(rowsRead, request.size(), listed -> listed.index().getCode());
    }

    public IndexDetails register(String code, String name, IndexValueType valueType) {
        return uniqueCode.inTransaction(code, null, () -> {
            uniqueCode.requireFree(code, null);

            return detailsOf(indexes.saveAndFlush(new Index(code, name, valueType)));
        });
    }

    /**
     * Replaces everything that a user registers in an index that is not
     * locked. A change with the values already stored saves nothing and
     * keeps the version.
     *
     * @param readVersion the version over which the user made the change
     */
    public IndexDetails replace(UUID id, BigInteger readVersion, String code, String name, IndexValueType valueType) {
        return uniqueCode.inTransaction(code, id, () -> {
            Index index = unlockedToChange(id);
            index.requireVersion(readVersion);
            uniqueCode.requireFree(code, id);
            index.replace(code, name, valueType);

            return detailsOf(indexes.saveAndFlush(index));
        });
    }

    @Transactional
    public void delete(UUID id) {
        indexes.delete(unlockedToChange(id));
    }

    // The row is held before the check, so that no value and no security
    // takes the index between the check and the change.
    private Index unlockedToChange(UUID id) {
        Index index = indexes.findToChange(id).orElseThrow(() -> new RecordNotFoundException("index", id));

        if (indexes.isLocked(index)) {
            throw new ConflictException("locked",
                    "The index " + index.getCode() + " is locked, because values or securities refer to it, so it can be"
                            + " neither changed nor deleted. Please register a new index with its values and move the"
                            + " securities to it.",
                    Map.of("code", index.getCode()));
        }

        return index;
    }

    // Read in the transaction of the call, as everything that its response shows.
    private IndexDetails detailsOf(Index index) {
        return new IndexDetails(index, indexes.isLocked(index), indexes.findLatestReferenceDate(index).orElse(null));
    }
}
