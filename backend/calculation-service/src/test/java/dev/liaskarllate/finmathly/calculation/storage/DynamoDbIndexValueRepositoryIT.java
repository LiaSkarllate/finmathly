package dev.liaskarllate.finmathly.calculation.storage;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import dev.liaskarllate.finmathly.calculation.index.IndexValue;
import dev.liaskarllate.finmathly.calculation.index.IndexValueType;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

@SpringBootTest
class DynamoDbIndexValueRepositoryIT {

    private static final UUID IPCA = UUID.fromString("0192f4a0-3b1d-7e5c-8a27-4d6f9e1c2b84");
    private static final UUID IGPM = UUID.fromString("0192f4a0-3b1d-7e5c-8a27-4d6f9e1c2b85");
    private static final LocalDate FEBRUARY = LocalDate.of(2026, 2, 1);
    private static final LocalDate MARCH = LocalDate.of(2026, 3, 1);
    private static final LocalDate APRIL = LocalDate.of(2026, 4, 1);

    @Autowired
    private DynamoDbIndexValueRepository indexValues;

    @Autowired
    private DynamoDbClient dynamoDb;

    @BeforeEach
    void emptyTheTable() {
        TestTables.empty(dynamoDb, indexValues.table());
    }

    private static IndexValue ipca(LocalDate referenceDate, String value, int version) {
        return new IndexValue(IPCA, "IPCA", referenceDate, IndexValueType.MONTHLY_INDEX_NUMBER, new BigDecimal(value), version);
    }

    @Test
    void findsTheValuesOfAnIndexFromTheStartToTheDayBeforeTheEndInDateOrder() {
        indexValues.saveIfNewer(ipca(APRIL, "7596.09", 1));
        indexValues.saveIfNewer(ipca(FEBRUARY, "7510.10", 1));
        indexValues.saveIfNewer(ipca(MARCH, "7550.00", 1));

        assertThat(indexValues.findBetween(IPCA, FEBRUARY, APRIL)).containsExactly(ipca(FEBRUARY, "7510.10", 1), ipca(MARCH, "7550.00", 1));
        assertThat(indexValues.findBetween(IPCA, FEBRUARY, APRIL.plusDays(1))).hasSize(3);
        assertThat(indexValues.findBetween(IPCA, FEBRUARY.plusDays(1), MARCH)).isEmpty();
        assertThat(indexValues.findBetween(IPCA, MARCH, MARCH)).isEmpty();
    }

    @Test
    void findsOnlyTheValuesOfTheIndexAskedFor() {
        indexValues.saveIfNewer(ipca(MARCH, "7550.00", 1));
        indexValues.saveIfNewer(new IndexValue(IGPM, "IGP-M", MARCH, IndexValueType.MONTHLY_INDEX_NUMBER, new BigDecimal("1200.5"), 1));

        assertThat(indexValues.findBetween(IPCA, FEBRUARY, APRIL)).containsExactly(ipca(MARCH, "7550.00", 1));
    }

    @Test
    void findsTheReferenceDateOfTheLatestValueOfAnIndex() {
        indexValues.saveIfNewer(ipca(MARCH, "7550.00", 1));
        indexValues.saveIfNewer(ipca(APRIL, "7596.09", 1));
        indexValues.saveIfNewer(ipca(FEBRUARY, "7510.10", 1));

        assertThat(indexValues.findLatestReferenceDate(IPCA)).contains(APRIL);
        assertThat(indexValues.findLatestReferenceDate(IGPM)).isEmpty();
    }

    @Test
    void aCorrectionOfAHigherVersionReplacesTheStoredValue() {
        indexValues.saveIfNewer(ipca(APRIL, "7596.09", 1));

        indexValues.saveIfNewer(ipca(APRIL, "7596.10", 2));

        assertThat(indexValues.findBetween(IPCA, APRIL, APRIL.plusDays(1))).containsExactly(ipca(APRIL, "7596.10", 2));
    }

    @Test
    void anOlderOrRepeatedVersionOfAValueIsDiscarded() {
        indexValues.saveIfNewer(ipca(APRIL, "7596.10", 2));

        indexValues.saveIfNewer(ipca(APRIL, "7596.09", 1));
        indexValues.saveIfNewer(ipca(APRIL, "7000.00", 2));

        assertThat(indexValues.findBetween(IPCA, APRIL, APRIL.plusDays(1))).containsExactly(ipca(APRIL, "7596.10", 2));
    }

    @Test
    void theVersionOfAValueIsApartFromTheVersionsOfTheOtherValuesOfItsIndex() {
        indexValues.saveIfNewer(ipca(MARCH, "7550.00", 5));

        indexValues.saveIfNewer(ipca(APRIL, "7596.09", 1));

        assertThat(indexValues.findBetween(IPCA, MARCH, APRIL.plusDays(1))).containsExactly(ipca(MARCH, "7550.00", 5), ipca(APRIL, "7596.09", 1));
    }
}
