package dev.liaskarllate.finmathly.registry.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import dev.liaskarllate.finmathly.registry.Row;

@SpringBootTest
@Transactional
class SecurityTablesIT {

    @Autowired
    private JdbcTemplate jdbc;

    private Row modality;
    private Row index;

    @BeforeEach
    void insertAModalityAndAnIndex() {
        modality = Row.modality().insertInto(jdbc);
        index = Row.index().insertInto(jdbc);
    }

    private Row security() {
        return Row.security(modality.id());
    }

    private Row indexedSecurity() {
        return security().with("index_id", index.id()).with("index_percentage", 1);
    }

    private Row eventOfAStoredSecurity() {
        return Row.event(security().insertInto(jdbc).id());
    }

    private void assertRefused(Row row, String constraint) {
        assertThatThrownBy(() -> row.insertInto(jdbc))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("\"" + constraint + "\"");
    }

    @Test
    void refusesAnIssueDateThatIsNotBeforeTheMaturityDate() {
        assertRefused(security().with("issue_date", LocalDate.of(2029, 1, 1)), "security_issue_date_check");
    }

    @Test
    void refusesACompoundingStartDateThatIsNotBeforeTheMaturityDate() {
        assertRefused(security().with("compounding_start_date", LocalDate.of(2029, 1, 1)),
                "security_compounding_start_date_check");
    }

    @Test
    void refusesAnAdjustmentStartDateAfterTheCompoundingStartDate() {
        assertRefused(indexedSecurity().with("adjustment_start_date", LocalDate.of(2026, 1, 10)),
                "security_adjustment_start_date_check");
    }

    @Test
    void acceptsAnAdjustmentStartDateOnTheCompoundingStartDate() {
        assertThatCode(() -> indexedSecurity().with("adjustment_start_date", LocalDate.of(2026, 1, 9)).insertInto(jdbc))
                .doesNotThrowAnyException();
    }

    @Test
    void refusesAnAdjustmentStartDateWithoutAnIndex() {
        assertRefused(security().with("adjustment_start_date", LocalDate.of(2026, 1, 9)),
                "security_adjustment_start_date_requires_index_check");
    }

    @Test
    void refusesAContractualRateOfMinusOneOrLess() {
        assertRefused(security().with("contractual_rate", -1), "security_contractual_rate_check");
    }

    @Test
    void acceptsANegativeContractualRateAboveMinusOne() {
        assertThatCode(() -> security().with("contractual_rate", -0.5).insertInto(jdbc)).doesNotThrowAnyException();
    }

    @Test
    void refusesAFaceValueAtIssueThatIsNotGreaterThanZero() {
        assertRefused(security().with("face_value_at_issue", 0), "security_face_value_at_issue_check");
    }

    @Test
    void refusesAnIndexPercentageThatIsNotGreaterThanZero() {
        assertRefused(indexedSecurity().with("index_percentage", 0), "security_index_percentage_check");
    }

    @Test
    void refusesAnIndexWithoutAnIndexPercentage() {
        assertRefused(indexedSecurity().with("index_percentage", null), "security_index_percentage_presence_check");
    }

    @Test
    void refusesAnIndexPercentageWithoutAnIndex() {
        assertRefused(security().with("index_percentage", 1), "security_index_percentage_presence_check");
    }

    @Test
    void refusesAnUnknownAmortizationBase() {
        assertRefused(security().with("amortization_base", "ADJUSTED_FACE_VALUE"), "security_amortization_base_check");
    }

    @Test
    void refusesASecurityWhoseModalityDoesNotExist() {
        assertRefused(Row.security(UUID.randomUUID()), "security_modality_id_fkey");
    }

    @Test
    void refusesASecurityWhoseIndexDoesNotExist() {
        assertRefused(indexedSecurity().with("index_id", UUID.randomUUID()), "security_index_id_fkey");
    }

    @ParameterizedTest
    @ValueSource(strings = { "modality", "index" })
    void refusesToDeleteAModalityOrAnIndexThatASecurityReferences(String table) {
        indexedSecurity().insertInto(jdbc);
        Object id = table.equals("modality") ? modality.id() : index.id();

        assertThatThrownBy(() -> jdbc.update("DELETE FROM " + table + " WHERE id = ?", id))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("\"security_" + table + "_id_fkey\"");
    }

    @Test
    void refusesAnAmortizationWithoutItsAmortizationFraction() {
        assertRefused(eventOfAStoredSecurity().with("event_type", "AMORTIZATION"),
                "event_amortization_fraction_presence_check");
    }

    @ParameterizedTest
    @ValueSource(strings = { "INTEREST_PAYMENT", "INTEREST_CAPITALIZATION" })
    void refusesAnAmortizationFractionInAnEventThatIsNotAnAmortization(String eventType) {
        assertRefused(eventOfAStoredSecurity().with("event_type", eventType).with("amortization_fraction", 0.5),
                "event_amortization_fraction_presence_check");
    }

    @ParameterizedTest
    @ValueSource(doubles = { 0, 1, -0.1, 1.5 })
    void refusesAnAmortizationFractionThatIsNotBetweenZeroAndOne(double fraction) {
        assertRefused(eventOfAStoredSecurity().with("event_type", "AMORTIZATION").with("amortization_fraction", fraction),
                "event_amortization_fraction_check");
    }

    @Test
    void refusesAnUnknownEventType() {
        assertRefused(eventOfAStoredSecurity().with("event_type", "MATURITY"), "event_event_type_check");
    }

    @Test
    void refusesTwoEventsOfTheSameTypeOnTheSameDate() {
        Row event = eventOfAStoredSecurity().insertInto(jdbc);

        assertRefused(event.with("id", UUID.randomUUID()), "event_security_id_event_date_event_type_key");
    }

    @Test
    void acceptsTwoEventsOfDifferentTypesOnTheSameDate() {
        Row event = eventOfAStoredSecurity().insertInto(jdbc);

        assertThatCode(() -> event.with("id", UUID.randomUUID()).with("event_type", "AMORTIZATION")
                .with("amortization_fraction", 0.5).insertInto(jdbc)).doesNotThrowAnyException();
    }

    @Test
    void refusesTwoHistoryRowsForTheSameVersionOfASecurity() {
        Row security = security().insertInto(jdbc);
        Row.securityHistory(security.id()).insertInto(jdbc);

        assertRefused(Row.securityHistory(security.id()), "security_history_security_id_version_key");
    }

    @Test
    void createsTheDatabaseIndexesThatServeTheLocksTheFiltersTheSearchAndTheRelay() {
        assertThat(jdbc.queryForList("SELECT indexname FROM pg_indexes WHERE schemaname = current_schema()", String.class))
                .contains("security_modality_id_idx", "security_index_id_idx", "security_code_pattern_idx",
                        "security_history_pending_publication_idx");
    }
}
