package dev.liaskarllate.finmathly.registry.modality;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import dev.liaskarllate.finmathly.registry.api.RecordNotFoundException;
import dev.liaskarllate.finmathly.registry.list.CodePageRequest;
import dev.liaskarllate.finmathly.registry.list.Page;
import dev.liaskarllate.finmathly.registry.rule.ConflictException;
import dev.liaskarllate.finmathly.registry.rule.UniqueCode;

@Service
public class ModalityService {

    private final ModalityRepository modalities;
    private final UniqueCode uniqueCode;

    ModalityService(ModalityRepository modalities, TransactionOperations transaction) {
        this.modalities = modalities;
        this.uniqueCode = new UniqueCode("modality", modalities::findByCode, transaction);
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
        return uniqueCode.inTransaction(code, null, () -> {
            uniqueCode.requireFree(code, null);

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
        return uniqueCode.inTransaction(code, id, () -> {
            Modality modality = unlockedToChange(id);
            modality.requireVersion(readVersion);
            ModalityRules checkedRules = rules.get();
            uniqueCode.requireFree(code, id);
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

    // Read in the transaction of the call, as everything that its response shows.
    private ModalityDetails detailsOf(Modality modality) {
        return new ModalityDetails(modality, modalities.isLocked(modality));
    }
}
