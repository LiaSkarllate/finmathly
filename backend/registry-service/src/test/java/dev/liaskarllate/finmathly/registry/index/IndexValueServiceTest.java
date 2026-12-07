package dev.liaskarllate.finmathly.registry.index;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.support.TransactionOperations;

import dev.liaskarllate.finmathly.registry.version.VersionConflictException;
import tools.jackson.databind.json.JsonMapper;

/** The addition of a value that the database refuses, which no test with one transaction reaches. */
class IndexValueServiceTest {

    private static final Clock JUNE_10 = Clock.fixed(Instant.parse("2026-06-10T15:00:00Z"), ZoneOffset.UTC);
    private static final UUID IPCA_ID = UUID.fromString("019b2f6e-7c1a-7000-8000-000000000004");
    private static final LocalDate APRIL = LocalDate.of(2026, 4, 1);
    private static final BigDecimal VALUE = new BigDecimal("7596.09");
    private static final IndexValueCondition ADDITION = new IndexValueCondition(null, true);

    private final Index ipca = new Index("IPCA", "IPCA", IndexValueType.MONTHLY_INDEX_NUMBER);
    private final IndexRepository indexes = mock(IndexRepository.class);
    private final IndexValueRepository indexValues = mock(IndexValueRepository.class);
    private final IndexValueHistoryRepository history = mock(IndexValueHistoryRepository.class);
    private final IndexValueService service = new IndexValueService(indexes, indexValues, history, JsonMapper.builder().build(),
            JUNE_10, TransactionOperations.withoutTransaction());

    @BeforeEach
    void theDatabaseRefusesTheValue() {
        when(indexes.findToReferTo(IPCA_ID)).thenReturn(Optional.of(ipca));
        when(indexes.findById(IPCA_ID)).thenReturn(Optional.of(ipca));
        when(indexValues.findToCorrect(ipca, APRIL)).thenReturn(Optional.empty());
        when(indexValues.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("refused"));
    }

    @Test
    void anAdditionThatAnotherCallMadeFirstFailsItsCondition() {
        IndexValue addedByTheOtherCall = new IndexValue(ipca, APRIL, new BigDecimal("7596.10"), JUNE_10);
        when(indexValues.findByIndexAndReferenceDate(ipca, APRIL)).thenReturn(Optional.of(addedByTheOtherCall));

        assertThatThrownBy(() -> service.put(IPCA_ID, APRIL, VALUE, ADDITION))
                .isInstanceOfSatisfying(VersionConflictException.class, conflict -> {
                    assertThat(conflict.getReadVersion()).isNull();
                    assertThat(conflict.getCurrentVersion()).isEqualTo(1);
                });
        verifyNoInteractions(history);
    }

    @Test
    void aRefusalThatTheConditionDoesNotExplainStaysAFailure() {
        when(indexValues.findByIndexAndReferenceDate(ipca, APRIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.put(IPCA_ID, APRIL, VALUE, ADDITION))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
