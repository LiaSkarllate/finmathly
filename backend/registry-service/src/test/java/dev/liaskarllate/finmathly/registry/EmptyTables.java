package dev.liaskarllate.finmathly.registry;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringExtension;

/**
 * Empties the tables of the test database around each test of a class that
 * saves its data as a call to the service does, without a transaction of the
 * test to roll it back. Before the test, so that it starts from empty tables
 * even after a run that stopped halfway. After it, so that the classes that
 * count on a rollback find nothing left.
 */
public final class EmptyTables implements BeforeEachCallback, AfterEachCallback {

    @Override
    public void beforeEach(ExtensionContext test) {
        empty(test);
    }

    @Override
    public void afterEach(ExtensionContext test) {
        empty(test);
    }

    private static void empty(ExtensionContext test) {
        JdbcTemplate jdbc = SpringExtension.getApplicationContext(test).getBean(JdbcTemplate.class);
        // The database of the local services holds data that no test may delete.
        assertThat(jdbc.queryForObject("SELECT current_database()", String.class)).endsWith("_test");
        jdbc.execute("TRUNCATE security_history, event, security, index_value_history, index_value, index, modality");
    }
}
