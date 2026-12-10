package dev.liaskarllate.finmathly.registry.rule;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;

/** The assertion that a piece of code breaks one rule, for the tests. */
public final class BrokenRules {

    private BrokenRules() {
    }

    public static void assertBroken(String type, Map<String, Object> fields, ThrowingCallable code) {
        assertThatThrownBy(code).isInstanceOfSatisfying(BrokenRuleException.class, broken -> {
            assertThat(broken.getType()).isEqualTo(type);
            assertThat(broken.getFields()).containsExactlyInAnyOrderEntriesOf(fields);
            assertThat(broken).hasMessageContaining("Please");
        });
    }
}
