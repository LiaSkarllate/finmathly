package dev.liaskarllate.finmathly.registry;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.jdbc.core.JdbcTemplate;

/**
 * A row written straight into a table, without the backend, to test what
 * PostgreSQL itself refuses. Each factory method gives a valid row, and a test
 * changes the columns that break the rule it tests.
 */
public final class Row {

    private final String table;
    private final Map<String, Object> values = new LinkedHashMap<>();

    private Row(String table) {
        this.table = table;
        with("id", UUID.randomUUID());
    }

    public static Row modality() {
        return new Row("modality").with("code", "NTN-F").with("name", "NTN-F")
                .with("category", "FIXED_RATE").with("index_factor_application", null)
                .with("has_contractual_rate", true)
                .with("contractual_rate_day_count_convention", "BUSINESS_SEMIANNUAL")
                .with("market_rate_day_count_convention", "BUSINESS_252")
                .with("input_decimal_places", 8)
                .with("intermediate_cut_rule", "TRUNCATE").with("intermediate_decimal_places", 14)
                .with("output_cut_rule", "TRUNCATE").with("output_decimal_places", 6)
                .with("allows_interest_payment", true).with("version", 1).audited();
    }

    public static Row index() {
        return new Row("index").with("code", "IPCA").with("name", "IPCA")
                .with("value_type", "MONTHLY_INDEX_NUMBER").with("version", 1).audited();
    }

    public static Row indexValue(Object indexId) {
        return new Row("index_value").with("index_id", indexId)
                .with("reference_date", LocalDate.of(2026, 4, 1)).with("value", "7596.09")
                .with("version", 1).audited();
    }

    public static Row indexValueHistory(Object indexValueId) {
        return new Row("index_value_history").with("index_value_id", indexValueId)
                .with("version", 1).with("snapshot", "{}").audited();
    }

    public static Row security(Object modalityId) {
        return new Row("security").with("code", "LTN-010129").with("name", "LTN January 2029")
                .with("modality_id", modalityId).with("face_value_at_issue", 1000)
                .with("issue_date", LocalDate.of(2026, 1, 9)).with("compounding_start_date", LocalDate.of(2026, 1, 9))
                .with("maturity_date", LocalDate.of(2029, 1, 1)).with("contractual_rate", 0.1)
                .with("version", 1).audited();
    }

    public static Row event(Object securityId) {
        return new Row("event").with("security_id", securityId).with("event_date", LocalDate.of(2027, 1, 1))
                .with("event_type", "INTEREST_PAYMENT").audited();
    }

    public static Row securityHistory(Object securityId) {
        return new Row("security_history").with("security_id", securityId)
                .with("version", 1).with("snapshot", "{}").audited();
    }

    public Row with(String column, Object value) {
        values.put(column, value);
        return this;
    }

    public Object id() {
        return values.get("id");
    }

    public Row insertInto(JdbcTemplate jdbc) {
        String columns = String.join(", ", values.keySet());
        String parameters = values.keySet().stream().map(Row::parameterOf).collect(Collectors.joining(", "));
        jdbc.update("INSERT INTO " + table + " (" + columns + ") VALUES (" + parameters + ")", values.values().toArray());
        return this;
    }

    private Row audited() {
        return with("created_at", OffsetDateTime.now()).with("created_by", "test")
                .with("updated_at", OffsetDateTime.now()).with("updated_by", "test");
    }

    private static String parameterOf(String column) {
        return switch (column) {
            case "snapshot" -> "?::jsonb";
            case "value" -> "?::numeric";
            default -> "?";
        };
    }
}
