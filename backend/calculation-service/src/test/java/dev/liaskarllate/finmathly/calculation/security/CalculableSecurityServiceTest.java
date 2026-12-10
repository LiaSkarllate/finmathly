package dev.liaskarllate.finmathly.calculation.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.calculation.index.IndexValue;
import dev.liaskarllate.finmathly.calculation.index.IndexValueReader;

class CalculableSecurityServiceTest {

    private static final LocalDate APRIL = LocalDate.of(2026, 4, 1);

    private final List<UUID> indexesAsked = new ArrayList<>();

    // Holds values of the IPCA up to April 2026, and none of any other index.
    private final IndexValueReader indexValues = new IndexValueReader() {

        @Override
        public List<IndexValue> findBetween(UUID indexId, LocalDate start, LocalDate end) {
            throw new UnsupportedOperationException("The list reads no value, only the date of the latest one.");
        }

        @Override
        public Optional<LocalDate> findLatestReferenceDate(UUID indexId) {
            indexesAsked.add(indexId);
            return indexId.equals(SecuritySnapshots.IPCA) ? Optional.of(APRIL) : Optional.empty();
        }
    };

    private List<CalculableSecurity> listOf(SecuritySnapshot... snapshots) {
        return new CalculableSecurityService(() -> List.of(snapshots), indexValues).list();
    }

    @Test
    void listsTheSecuritiesInTheOrderOfTheirCode() {
        SecuritySnapshot ntnB = SecuritySnapshots.ntnB2031().build();
        SecuritySnapshot ltn = SecuritySnapshots.ltn2029().build();
        SecuritySnapshot bond = SecuritySnapshots.fixedRateBond().build();

        assertThat(listOf(ntnB, ltn, bond)).extracting(CalculableSecurity::snapshot).containsExactly(bond, ltn, ntnB);
    }

    @Test
    void eachSecurityComesWithTheReferenceDateOfTheLatestValueOfItsIndex() {
        assertThat(listOf(SecuritySnapshots.ntnB2031().build())).extracting(CalculableSecurity::latestReferenceDate).containsExactly(APRIL);
    }

    @Test
    void anIndexWithoutAnyValueHasNoLatestReferenceDate() {
        assertThat(listOf(SecuritySnapshots.diBill().build())).extracting(CalculableSecurity::latestReferenceDate).containsOnlyNulls();
    }

    @Test
    void aSecurityWithoutAnIndexHasNoLatestReferenceDateAndAsksForNone() {
        assertThat(listOf(SecuritySnapshots.ltn2029().build())).extracting(CalculableSecurity::latestReferenceDate).containsOnlyNulls();
        assertThat(indexesAsked).isEmpty();
    }

    @Test
    void anIndexThatSeveralSecuritiesShareIsAskedOnce() {
        SecuritySnapshot first = SecuritySnapshots.ntnB2031().build();
        SecuritySnapshot second = SecuritySnapshots.ntnB2031().withId(UUID.randomUUID()).build();

        assertThat(listOf(first, second)).extracting(CalculableSecurity::latestReferenceDate).containsExactly(APRIL, APRIL);
        assertThat(indexesAsked).containsExactly(SecuritySnapshots.IPCA);
    }
}
