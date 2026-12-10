package dev.liaskarllate.finmathly.registry.rule;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.lang.Nullable;
import org.springframework.transaction.support.TransactionOperations;

import dev.liaskarllate.finmathly.registry.audit.AuditedEntity;

/** The rule that a code names one record of its kind, for the modalities, the indexes and the securities. */
public final class UniqueCode {

    private final String kind;
    private final Function<String, Optional<? extends AuditedEntity>> holderOfCode;
    private final TransactionOperations transaction;

    /**
     * @param kind         the kind of record, in one lowercase word of the domain, such as modality
     * @param holderOfCode finds the record of that kind with a code
     */
    public UniqueCode(String kind, Function<String, Optional<? extends AuditedEntity>> holderOfCode,
            TransactionOperations transaction) {
        this.kind = kind;
        this.holderOfCode = holderOfCode;
        this.transaction = transaction;
    }

    /**
     * Refuses a code that another record of the kind holds, and names that record.
     *
     * @param idOfTheRecord the id of the record that takes the code, which may hold it already, or null for a new record
     */
    public void requireFree(String code, @Nullable UUID idOfTheRecord) {
        holderOfCode.apply(code)
                .filter(holder -> !holder.getId().equals(idOfTheRecord))
                .ifPresent(holder -> {
                    throw new ConflictException("code-taken",
                            "The code " + code + " already belongs to another " + kind + ", and a code names one (1) record."
                                    + " Please choose another code.",
                            Map.of("code", code, kind + "Id", holder.getId(), "updatedBy", holder.getUpdatedBy(),
                                    "updatedAt", holder.getUpdatedAt()));
                });
    }

    /**
     * Runs, in one transaction, a change that saves a record under a code.
     * Two calls at the same time can both find the code free, and the unique
     * constraint of the database then refuses the second one. Its error names
     * the record that took the code, which is read after the transaction ended.
     */
    public <T> T inTransaction(String code, @Nullable UUID idOfTheRecord, Supplier<T> change) {
        try {
            return transaction.execute(status -> change.get());
        } catch (DataIntegrityViolationException refusedByTheDatabase) {
            requireFree(code, idOfTheRecord);
            throw refusedByTheDatabase;
        }
    }
}
