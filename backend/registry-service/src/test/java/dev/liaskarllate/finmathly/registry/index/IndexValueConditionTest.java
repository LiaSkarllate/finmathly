package dev.liaskarllate.finmathly.registry.index;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import dev.liaskarllate.finmathly.registry.api.InvalidRequest;
import dev.liaskarllate.finmathly.registry.api.InvalidRequest.Reason;
import dev.liaskarllate.finmathly.registry.api.InvalidRequestException;
import dev.liaskarllate.finmathly.registry.api.PreconditionRequiredException;
import dev.liaskarllate.finmathly.registry.version.VersionConflictException;

class IndexValueConditionTest {

    private static final Clock JUNE_10 = Clock.fixed(Instant.parse("2026-06-10T15:00:00Z"), ZoneOffset.UTC);
    private static final Instant SAVED_AT = Instant.parse("2026-05-12T14:30:00Z");
    private static final BigInteger ONE = BigInteger.ONE;
    private static final BigInteger TWO = BigInteger.TWO;
    private static final Optional<IndexValue> NO_VALUE = Optional.empty();

    /** The value of April, stored at version 1 by maria. */
    private static Optional<IndexValue> april() {
        Index ipca = new Index("IPCA", "IPCA", IndexValueType.MONTHLY_INDEX_NUMBER);
        IndexValue april = new IndexValue(ipca, LocalDate.of(2026, 4, 1), new BigDecimal("7596.09"), JUNE_10);
        ReflectionTestUtils.setField(april, "updatedBy", "maria");
        ReflectionTestUtils.setField(april, "updatedAt", SAVED_AT);
        return Optional.of(april);
    }

    private static void assertConflict(BigInteger readVersion, Integer currentVersion, ThrowingCallable call) {
        assertThatThrownBy(call).isInstanceOfSatisfying(VersionConflictException.class, conflict -> {
            assertThat(conflict.getReadVersion()).isEqualTo(readVersion);
            assertThat(conflict.getCurrentVersion()).isEqualTo(currentVersion);
            assertThat(conflict.getUpdatedBy()).isEqualTo(currentVersion == null ? null : "maria");
            assertThat(conflict.getUpdatedAt()).isEqualTo(currentVersion == null ? null : SAVED_AT);
        });
    }

    private static void assertMalformed(String header, ThrowingCallable call) {
        assertThatThrownBy(call).isInstanceOfSatisfying(InvalidRequestException.class,
                malformed -> assertThat(malformed.getInvalid()).isEqualTo(new InvalidRequest(header, Reason.FORMAT)));
    }

    @Test
    void aCallWithNeitherHeaderIsRefused() {
        assertThatThrownBy(() -> IndexValueCondition.of(null, null)).isInstanceOf(PreconditionRequiredException.class)
                .hasMessageContaining("If-None-Match: *");
    }

    @Test
    void ifNoneMatchCarriesOnlyTheAsterisk() {
        assertThat(IndexValueCondition.of(null, "*")).isEqualTo(new IndexValueCondition(null, true));
        assertMalformed("If-None-Match", () -> IndexValueCondition.of(null, "\"1\""));
        assertMalformed("If-None-Match", () -> IndexValueCondition.of(null, ""));
    }

    @Test
    void ifMatchCarriesTheVersionThatTheUserRead() {
        assertThat(IndexValueCondition.of("\"3\"", null)).isEqualTo(new IndexValueCondition(BigInteger.valueOf(3), false));
        assertMalformed("If-Match", () -> IndexValueCondition.of("*", null));
    }

    @Test
    void aCorrectionNeedsTheValueAtTheVersionRead() {
        assertThatCode(() -> new IndexValueCondition(ONE, false).requireMetBy(april())).doesNotThrowAnyException();
        assertConflict(TWO, 1, () -> new IndexValueCondition(TWO, false).requireMetBy(april()));
    }

    @Test
    void aCorrectionOfADateWithoutAValueFindsNoCurrentVersion() {
        assertConflict(ONE, null, () -> new IndexValueCondition(ONE, false).requireMetBy(NO_VALUE));
    }

    @Test
    void anAdditionNeedsADateWithoutAValueAndNamesNoVersionRead() {
        assertThatCode(() -> new IndexValueCondition(null, true).requireMetBy(NO_VALUE)).doesNotThrowAnyException();
        assertConflict(null, 1, () -> new IndexValueCondition(null, true).requireMetBy(april()));
    }

    @Test
    void aCallWithBothHeadersAlwaysFails() {
        assertConflict(ONE, null, () -> new IndexValueCondition(ONE, true).requireMetBy(NO_VALUE));
        assertConflict(TWO, 1, () -> new IndexValueCondition(TWO, true).requireMetBy(april()));
        assertConflict(null, 1, () -> new IndexValueCondition(ONE, true).requireMetBy(april()));
    }
}
