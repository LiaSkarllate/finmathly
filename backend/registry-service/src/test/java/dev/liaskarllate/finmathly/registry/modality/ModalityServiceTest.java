package dev.liaskarllate.finmathly.registry.modality;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.support.TransactionOperations;

import dev.liaskarllate.finmathly.registry.rule.BrokenRules;

class ModalityServiceTest {

    private static final UUID HOLDER_ID = UUID.fromString("019b2f6e-7c1a-7000-8000-000000000002");
    private static final Instant SAVED_AT = Instant.parse("2026-03-02T14:30:00Z");

    private final ModalityRepository modalities = mock(ModalityRepository.class);
    private final ModalityService service = new ModalityService(modalities, TransactionOperations.withoutTransaction());

    private static Modality savedByMaria() {
        Modality holder = Modalities.ntnB();
        ReflectionTestUtils.setField(holder, "id", HOLDER_ID);
        ReflectionTestUtils.setField(holder, "updatedBy", "maria");
        ReflectionTestUtils.setField(holder, "updatedAt", SAVED_AT);
        return holder;
    }

    @Test
    void aCodeTakenBetweenTheCheckAndTheSaveStillNamesTheModalityThatTookIt() {
        when(modalities.findByCode("NTN-B")).thenReturn(Optional.empty(), Optional.of(savedByMaria()));
        when(modalities.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("modality_code_key"));

        BrokenRules.assertBroken("code-taken",
                Map.of("code", "NTN-B", "modalityId", HOLDER_ID, "updatedBy", "maria", "updatedAt", SAVED_AT),
                () -> service.register("NTN-B", "NTN-B", Modalities.NTN_B_RULES));
    }

    @Test
    void aRefusalOfTheDatabaseForAnotherReasonIsNotBlamedOnTheCode() {
        when(modalities.findByCode("NTN-B")).thenReturn(Optional.empty());
        when(modalities.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("modality_name_check"));

        assertThatExceptionOfType(DataIntegrityViolationException.class)
                .isThrownBy(() -> service.register("NTN-B", "NTN-B", Modalities.NTN_B_RULES));
    }
}
