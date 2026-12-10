package dev.liaskarllate.finmathly.registry.modality;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import dev.liaskarllate.finmathly.registry.api.RecordNotFoundException;
import dev.liaskarllate.finmathly.registry.list.CodePageRequest;
import dev.liaskarllate.finmathly.registry.list.Page;
import dev.liaskarllate.finmathly.registry.rule.ConflictException;

@Service
public class ModalityService {

    private final ModalityRepository modalities;
    private final TransactionOperations transaction;

    ModalityService(ModalityRepository modalities, TransactionOperations transaction) {
        this.modalities = modalities;
        this.transaction = transaction;
    }

    @Transactional(readOnly = true)
    public ModalityDetails find(UUID id) {
        return detailsOf(modalities.findById(id).orElseThrow(() -> new RecordNotFoundException("modality", id)));
    }

    @Transactional(readOnly = true)
    public Page<Modality, String> list(CodePageRequest request) {
        List<Modality> rowsRead = modalities.findPage(request.codePattern(), request.after(), Page.rowsToRead(request.size()));

        return Page.of(rowsRead, request.size(), Modality::getCode);
    }

    public ModalityDetails register(String code, String name, ModalityRules rules) {
        return savedUnderCode(code, null, () -> {
            requireCodeFree(code, null);

            return detailsOf(modalities.saveAndFlush(new Modality(code, name, rules)));
        });
    }

    /**
     * Replaces everything that a user registers in a modality that is not
     * locked. A change with the values already stored saves nothing and
     * keeps the version.
     *
     * @param readVersion the version over which the user made the change
     * @param rules       builds the rules of the modality, and checks them, once the stored modality and the
     *                    version that the user read are checked
     */
    public ModalityDetails replace(UUID id, BigInteger readVersion, String code, String name, Supplier<ModalityRules> rules) {
        return savedUnderCode(code, id, () -> {
            Modality modality = unlockedToChange(id);
            modality.requireVersion(readVersion);
            ModalityRules checkedRules = rules.get();
            requireCodeFree(code, id);
            modality.replace(code, name, checkedRules);

            return detailsOf(modalities.saveAndFlush(modality));
        });
    }

    @Transactional
    public void delete(UUID id) {
        modalities.delete(unlockedToChange(id));
    }

    // The row is held before the check, so that no security takes the
    // modality between the check and the change.
    private Modality unlockedToChange(UUID id) {
        Modality modality = modalities.findToChange(id).orElseThrow(() -> new RecordNotFoundException("modality", id));

        if (modalities.isLocked(modality)) {
            throw new ConflictException("locked",
                    "The modality " + modality.getCode() + " is locked, because securities refer to it, so it can be"
                            + " neither changed nor deleted. Please register a new modality and move the securities to it.",
                    Map.of("code", modality.getCode()));
        }

        return modality;
    }

    // Two calls at the same time can both find the code free. The unique
    // constraint of the database then refuses the second one, after its
    // transaction ended, and its error still names the record that took the code.
    private ModalityDetails savedUnderCode(String code, @Nullable UUID idOfTheModality, Supplier<ModalityDetails> change) {
        try {
            return transaction.execute(status -> change.get());
        } catch (DataIntegrityViolationException refusedByTheDatabase) {
            requireCodeFree(code, idOfTheModality);
            throw refusedByTheDatabase;
        }
    }

    private void requireCodeFree(String code, @Nullable UUID idOfTheModality) {
        modalities.findByCode(code)
                .filter(holder -> !holder.getId().equals(idOfTheModality))
                .ifPresent(holder -> {
                    throw new ConflictException("code-taken",
                            "The code " + code + " already belongs to another modality, and a code names one (1) record."
                                    + " Please choose another code.",
                            Map.of("code", code, "modalityId", holder.getId(), "updatedBy", holder.getUpdatedBy(),
                                    "updatedAt", holder.getUpdatedAt()));
                });
    }

    // Read in the transaction of the call, as everything that its response shows.
    private ModalityDetails detailsOf(Modality modality) {
        return new ModalityDetails(modality, modalities.isLocked(modality));
    }
}
