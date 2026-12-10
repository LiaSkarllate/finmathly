package dev.liaskarllate.finmathly.registry.rule;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.support.TransactionOperations;

import dev.liaskarllate.finmathly.registry.audit.AuditedEntity;
import dev.liaskarllate.finmathly.registry.modality.Modalities;

class UniqueCodeTest {

    private static final UUID HOLDER_ID = UUID.fromString("019b2f6e-7c1a-7000-8000-000000000002");
    private static final UUID ANOTHER_ID = UUID.fromString("019b2f6e-7c1a-7000-8000-000000000003");
    private static final Instant SAVED_AT = Instant.parse("2026-03-02T14:30:00Z");
    private static final Map<String, Object> TAKEN_BY_THE_HOLDER = Map.of("code", "NTN-B", "modalityId", HOLDER_ID,
            "updatedBy", "maria", "updatedAt", SAVED_AT);

    private static Optional<AuditedEntity> holder() {
        AuditedEntity holder = Modalities.ntnB();
        ReflectionTestUtils.setField(holder, "id", HOLDER_ID);
        ReflectionTestUtils.setField(holder, "updatedBy", "maria");
        ReflectionTestUtils.setField(holder, "updatedAt", SAVED_AT);
        return Optional.of(holder);
    }

    /** A rule over a code whose holder is each of the given answers in turn, one for each time it is read. */
    private static UniqueCode uniqueCodeHeldBy(List<Optional<AuditedEntity>> holderAtEachRead) {
        Queue<Optional<AuditedEntity>> reads = new ArrayDeque<>(holderAtEachRead);
        return new UniqueCode("modality", code -> reads.remove(), TransactionOperations.withoutTransaction());
    }

    @Test
    void acceptsACodeThatNoRecordHoldsOrThatTheRecordItselfHolds() {
        assertThatCode(() -> uniqueCodeHeldBy(List.of(Optional.empty())).requireFree("NTN-B", null)).doesNotThrowAnyException();
        assertThatCode(() -> uniqueCodeHeldBy(List.of(holder())).requireFree("NTN-B", HOLDER_ID)).doesNotThrowAnyException();
    }

    @Test
    void refusesACodeThatAnotherRecordHoldsAndNamesThatRecord() {
        BrokenRules.assertBroken("code-taken", TAKEN_BY_THE_HOLDER,
                () -> uniqueCodeHeldBy(List.of(holder())).requireFree("NTN-B", null));
        BrokenRules.assertBroken("code-taken", TAKEN_BY_THE_HOLDER,
                () -> uniqueCodeHeldBy(List.of(holder())).requireFree("NTN-B", ANOTHER_ID));
    }

    @Test
    void aChangeThatTheDatabaseAcceptsReturnsWhatItSaved() {
        assertThat(uniqueCodeHeldBy(List.of()).inTransaction("NTN-B", null, () -> "saved")).isEqualTo("saved");
    }

    @Test
    void aCodeTakenBetweenTheCheckAndTheSaveStillNamesTheRecordThatTookIt() {
        UniqueCode uniqueCode = uniqueCodeHeldBy(List.of(Optional.empty(), holder()));

        BrokenRules.assertBroken("code-taken", TAKEN_BY_THE_HOLDER, () -> uniqueCode.inTransaction("NTN-B", null, () -> {
            uniqueCode.requireFree("NTN-B", null);
            throw new DataIntegrityViolationException("modality_code_key");
        }));
    }

    @Test
    void aRefusalOfTheDatabaseForAnotherReasonIsNotBlamedOnTheCode() {
        UniqueCode uniqueCode = uniqueCodeHeldBy(List.of(Optional.empty()));

        assertThatExceptionOfType(DataIntegrityViolationException.class)
                .isThrownBy(() -> uniqueCode.inTransaction("NTN-B", null, () -> {
                    throw new DataIntegrityViolationException("modality_name_check");
                }));
    }
}
