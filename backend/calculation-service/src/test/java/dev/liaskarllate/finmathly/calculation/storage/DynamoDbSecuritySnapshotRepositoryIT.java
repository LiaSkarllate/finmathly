package dev.liaskarllate.finmathly.calculation.storage;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.UUID;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import dev.liaskarllate.finmathly.calculation.security.EventType;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshot;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshots;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

@SpringBootTest
class DynamoDbSecuritySnapshotRepositoryIT {

    @Autowired
    private DynamoDbSecuritySnapshotRepository snapshots;

    @Autowired
    private DynamoDbClient dynamoDb;

    @BeforeEach
    void emptyTheTable() {
        TestTables.empty(dynamoDb, snapshots.table());
    }

    private static SecuritySnapshot ntnBAt(int version, String name) {
        return SecuritySnapshots.ntnB2031().named(name).atVersion(version).build();
    }

    @Test
    void storesASnapshotAndFindsItByTheIdOfItsSecurity() {
        SecuritySnapshot ntnB = SecuritySnapshots.ntnB2031().build();

        snapshots.saveIfNewer(ntnB);

        assertThat(snapshots.find(ntnB.securityId())).contains(ntnB);
    }

    @Test
    void findsNoSnapshotOfASecurityThatNeverArrived() {
        assertThat(snapshots.find(UUID.randomUUID())).isEmpty();
    }

    @Test
    void aSnapshotOfAHigherVersionReplacesTheStoredOne() {
        snapshots.saveIfNewer(ntnBAt(1, "First name"));

        snapshots.saveIfNewer(ntnBAt(2, "Second name"));

        assertThat(snapshots.find(ntnBAt(1, "").securityId())).contains(ntnBAt(2, "Second name"));
    }

    @Test
    void aSnapshotOfAnOlderVersionThatArrivesLateIsDiscarded() {
        snapshots.saveIfNewer(ntnBAt(3, "Third name"));

        snapshots.saveIfNewer(ntnBAt(2, "Second name"));

        assertThat(snapshots.find(ntnBAt(1, "").securityId())).contains(ntnBAt(3, "Third name"));
    }

    @Test
    void aRepeatedSnapshotIsDiscarded() {
        snapshots.saveIfNewer(ntnBAt(2, "Second name"));

        snapshots.saveIfNewer(ntnBAt(2, "The same version again"));

        assertThat(snapshots.find(ntnBAt(1, "").securityId())).contains(ntnBAt(2, "Second name"));
    }

    @Test
    void listsTheLatestSnapshotOfEverySecurity() {
        SecuritySnapshot ntnB = SecuritySnapshots.ntnB2031().build();
        SecuritySnapshot ltn = SecuritySnapshots.ltn2029().withId(UUID.randomUUID()).build();
        snapshots.saveIfNewer(ntnB);
        snapshots.saveIfNewer(ltn);

        assertThat(snapshots.findAll()).containsExactlyInAnyOrder(ntnB, ltn);
    }

    @Test
    void listsEverySecurityWhenTheTableTakesMoreThanOnePageToRead() {
        // A page of a scan holds up to 1 MB, and each of these snapshots takes about 200 KB.
        SecuritySnapshots withALongSchedule = SecuritySnapshots.ltn2029();
        IntStream.range(0, 3000).forEach(day -> withALongSchedule.withEvent(LocalDate.of(2026, 1, 3).plusDays(day % 1000), EventType.INTEREST_PAYMENT));
        IntStream.range(0, 7).forEach(security -> snapshots.saveIfNewer(withALongSchedule.withId(UUID.randomUUID()).build()));

        assertThat(snapshots.findAll()).hasSize(7);
    }
}
