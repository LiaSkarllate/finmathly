package dev.liaskarllate.finmathly.registry.security;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiFunction;

import org.springframework.data.auditing.AuditingHandler;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import dev.liaskarllate.finmathly.registry.api.RecordNotFoundException;
import dev.liaskarllate.finmathly.registry.index.Index;
import dev.liaskarllate.finmathly.registry.index.IndexRepository;
import dev.liaskarllate.finmathly.registry.list.CodePageRequest;
import dev.liaskarllate.finmathly.registry.list.Page;
import dev.liaskarllate.finmathly.registry.modality.Modality;
import dev.liaskarllate.finmathly.registry.modality.ModalityRepository;
import dev.liaskarllate.finmathly.registry.rule.BrokenRuleException;
import dev.liaskarllate.finmathly.registry.rule.UniqueCode;
import tools.jackson.databind.json.JsonMapper;

@Service
public class SecurityService {

    private final SecurityRepository securities;
    private final SecurityHistoryRepository history;
    private final ModalityRepository modalities;
    private final IndexRepository indexes;
    private final AuditingHandler auditing;
    private final JsonMapper json;
    private final UniqueCode uniqueCode;

    SecurityService(SecurityRepository securities, SecurityHistoryRepository history, ModalityRepository modalities,
            IndexRepository indexes, AuditingHandler auditing, JsonMapper json, TransactionOperations transaction) {
        this.securities = securities;
        this.history = history;
        this.modalities = modalities;
        this.indexes = indexes;
        this.auditing = auditing;
        this.json = json;
        this.uniqueCode = new UniqueCode("security", securities::findByCode, transaction);
    }

    @Transactional(readOnly = true)
    public Security find(UUID id) {
        return securities.findById(id).orElseThrow(() -> new RecordNotFoundException("security", id));
    }

    /**
     * @param modalityId the only modality to keep, or null to keep them all
     * @param indexId    the only index to keep, or null to keep them all
     */
    @Transactional(readOnly = true)
    public Page<SecuritySummary, String> list(CodePageRequest request, @Nullable UUID modalityId, @Nullable UUID indexId) {
        List<SecuritySummary> rowsRead = securities.findPage(request.codePattern(), request.after(), modalityId, indexId,
                Page.rowsToRead(request.size()));
        return Page.of(rowsRead, request.size(), SecuritySummary::code);
    }

    /** Returns the versions of a security, the latest first. */
    @Transactional(readOnly = true)
    public List<SecurityVersion> versionsOf(UUID id) {
        return history.findVersions(find(id));
    }

    /** Returns one version of a security, with its security snapshot as it was stored. */
    @Transactional(readOnly = true)
    public SecurityHistory versionOf(UUID id, int version) {
        Security security = find(id);

        return history.findBySecurityAndVersion(security, version)
                .orElseThrow(() -> new RecordNotFoundException("The security " + security.getCode() + " has no version "
                        + version + ". Please read its versions again."));
    }

    /**
     * Registers a security as version 1, with its security snapshot in its
     * history.
     *
     * @param attributesWith builds the attributes of the security, and checks its rules, once its modality and its
     *                       index, if any, are read
     */
    public Security register(String code, UUID modalityId, @Nullable UUID indexId,
            BiFunction<Modality, Index, SecurityAttributes> attributesWith) {
        return uniqueCode.inTransaction(code, null, () -> {
            SecurityAttributes attributes = attributesWith.apply(modalityToReferTo(modalityId), indexToReferTo(indexId));
            uniqueCode.requireFree(code, null);

            return savedSince(0, new Security(attributes));
        });
    }

    /**
     * Replaces the whole contract of a security, its event schedule included,
     * which makes a new version with its security snapshot. A change with
     * the values already stored saves nothing and keeps the version.
     *
     * @param readVersion    the version over which the user made the change
     * @param attributesWith builds the attributes of the security, and checks its rules, once its modality and its
     *                       index, if any, are read
     */
    public Security replace(UUID id, BigInteger readVersion, String code, UUID modalityId, @Nullable UUID indexId,
            BiFunction<Modality, Index, SecurityAttributes> attributesWith) {
        return uniqueCode.inTransaction(code, id, () -> {
            Security security = securities.findToChange(id).orElseThrow(() -> new RecordNotFoundException("security", id));
            security.requireVersion(readVersion);
            SecurityAttributes attributes = attributesWith.apply(modalityToReferTo(modalityId), indexToReferTo(indexId));
            uniqueCode.requireFree(code, id);

            int storedVersion = security.getVersion();
            if (security.replace(attributes)) {
                // JPA does not count a change of the event schedule alone, so
                // the audit attributes make it a change of the security.
                auditing.markModified(security);
            }
            return savedSince(storedVersion, security);
        });
    }

    // The version rises only when the flush saves a change, so it is read after the flush.
    private Security savedSince(int storedVersion, Security security) {
        Security saved = securities.saveAndFlush(security);
        if (saved.getVersion() > storedVersion) {
            history.save(new SecurityHistory(saved, json.writeValueAsString(SecuritySnapshot.of(saved))));
        }
        return saved;
    }

    // The rows of the modality and of the index are held until the
    // transaction ends, so that no one changes or deletes either of them
    // while the security takes them.
    private Modality modalityToReferTo(UUID id) {
        return modalities.findToReferTo(id).orElseThrow(() -> new BrokenRuleException("modality-missing",
                "The modality of this security no longer exists. Please choose another modality.", Map.of()));
    }

    @Nullable
    private Index indexToReferTo(@Nullable UUID id) {
        if (id == null) {
            return null;
        }
        return indexes.findToReferTo(id).orElseThrow(() -> new BrokenRuleException("index-missing",
                "The index of this security no longer exists. Please choose another index.", Map.of()));
    }
}
