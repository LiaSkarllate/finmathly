package dev.liaskarllate.finmathly.registry.index;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import dev.liaskarllate.finmathly.registry.Row;
import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
class IndexTablesIT {

    private static final LocalDate APRIL_2026 = LocalDate.of(2026, 4, 1);

    @Autowired
    private IndexRepository indexes;

    @Autowired
    private IndexValueRepository indexValues;

    @Autowired
    private IndexValueHistoryRepository history;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private EntityManager entityManager;

    private IndexValue savedValue(String value) {
        Index ipca = indexes.saveAndFlush(new Index("IPCA", "IPCA", IndexValueType.MONTHLY_INDEX_NUMBER));
        return indexValues.saveAndFlush(new IndexValue(ipca, APRIL_2026, new BigDecimal(value), Clock.systemUTC()));
    }

    private void assertRefused(Row row, String constraint) {
        assertThatThrownBy(() -> row.insertInto(jdbc))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("\"" + constraint + "\"");
    }

    @Test
    void refusesAnUnknownIndexValueType() {
        assertRefused(Row.index().with("value_type", "WEEKLY_RATE"), "index_value_type_check");
    }

    @Test
    void refusesTwoValuesOfAnIndexOnTheSameReferenceDate() {
        Row index = Row.index().insertInto(jdbc);
        Row.indexValue(index.id()).insertInto(jdbc);

        assertRefused(Row.indexValue(index.id()), "index_value_index_id_reference_date_key");
    }

    @Test
    void refusesAValueOfAnIndexThatDoesNotExist() {
        assertRefused(Row.indexValue(UUID.randomUUID()), "index_value_index_id_fkey");
    }

    @Test
    void refusesToDeleteAnIndexThatHasAValue() {
        Row index = Row.index().insertInto(jdbc);
        Row.indexValue(index.id()).insertInto(jdbc);

        assertThatThrownBy(() -> jdbc.update("DELETE FROM index WHERE id = ?", index.id()))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("\"index_value_index_id_fkey\"");
    }

    @Test
    void refusesTwoHistoryRowsForTheSameVersionOfAnIndexValue() {
        Row index = Row.index().insertInto(jdbc);
        Row indexValue = Row.indexValue(index.id()).insertInto(jdbc);
        Row.indexValueHistory(indexValue.id()).insertInto(jdbc);

        assertRefused(Row.indexValueHistory(indexValue.id()), "index_value_history_index_value_id_version_key");
    }

    @Test
    void keepsEveryDigitAndEveryDecimalPlaceOfAValue() {
        IndexValue value = savedValue("0.14650000000000000000123456789012345678900");
        entityManager.clear();

        assertThat(indexValues.findById(value.getId()).orElseThrow().getValue())
                .isEqualTo(new BigDecimal("0.14650000000000000000123456789012345678900"));
    }

    @Test
    void startsTheVersionOfAValueAtOneAndIncreasesItByOneOnACorrection() {
        IndexValue value = savedValue("7596.09");
        assertThat(value.getVersion()).isEqualTo(1);

        value.correct(new BigDecimal("7596.10"));
        indexValues.saveAndFlush(value);

        assertThat(value.getVersion()).isEqualTo(2);
    }

    @Test
    void neverChangesTheReferenceDateOfAStoredValue() {
        IndexValue value = savedValue("7596.09");

        assertThat(jdbc.queryForObject("SELECT reference_date FROM index_value WHERE id = ?", LocalDate.class, value.getId()))
                .isEqualTo(APRIL_2026);
        assertThat(IndexValue.class.getDeclaredMethods()).noneMatch(method -> method.getName().startsWith("set"));
    }

    @Test
    void storesTheSnapshotOfAVersionAsJsonAndLeavesItPendingPublication() {
        IndexValue value = savedValue("7596.09");
        IndexValueHistory row = history.saveAndFlush(new IndexValueHistory(value, "{\"value\": \"7596.09\", \"version\": 1}"));
        entityManager.clear();

        IndexValueHistory stored = history.findById(row.getId()).orElseThrow();
        assertThat(stored.getVersion()).isEqualTo(1);
        assertThat(stored.getPublishedAt()).isNull();
        assertThat(jdbc.queryForObject("SELECT snapshot ->> 'value' FROM index_value_history WHERE id = ?", String.class, row.getId()))
                .isEqualTo("7596.09");
    }

    @Test
    void recordsWhenTheSnapshotOfAVersionWasPublished() {
        IndexValueHistory row = history.saveAndFlush(new IndexValueHistory(savedValue("7596.09"), "{}"));
        Instant publishedAt = Instant.now().truncatedTo(ChronoUnit.MICROS);

        row.markPublished(publishedAt);
        history.saveAndFlush(row);
        entityManager.clear();

        assertThat(history.findById(row.getId()).orElseThrow().getPublishedAt()).isEqualTo(publishedAt);
    }

    @Test
    void createsTheDatabaseIndexesThatServeTheSearchByCodeAndTheRelay() {
        assertThat(jdbc.queryForList("SELECT indexname FROM pg_indexes WHERE schemaname = current_schema()", String.class))
                .contains("modality_code_pattern_idx", "index_code_pattern_idx", "index_value_history_pending_publication_idx");
    }
}
