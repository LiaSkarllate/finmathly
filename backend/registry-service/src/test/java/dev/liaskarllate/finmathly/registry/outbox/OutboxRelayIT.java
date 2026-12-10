package dev.liaskarllate.finmathly.registry.outbox;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import dev.liaskarllate.finmathly.registry.index.Index;
import dev.liaskarllate.finmathly.registry.index.IndexRepository;
import dev.liaskarllate.finmathly.registry.index.IndexValue;
import dev.liaskarllate.finmathly.registry.index.IndexValueHistory;
import dev.liaskarllate.finmathly.registry.index.IndexValueHistoryRepository;
import dev.liaskarllate.finmathly.registry.index.IndexValueRepository;
import dev.liaskarllate.finmathly.registry.index.IndexValueType;
import dev.liaskarllate.finmathly.registry.modality.Modalities;
import dev.liaskarllate.finmathly.registry.modality.Modality;
import dev.liaskarllate.finmathly.registry.modality.ModalityRepository;
import dev.liaskarllate.finmathly.registry.security.Securities;
import dev.liaskarllate.finmathly.registry.security.Security;
import dev.liaskarllate.finmathly.registry.security.SecurityHistory;
import dev.liaskarllate.finmathly.registry.security.SecurityHistoryRepository;
import dev.liaskarllate.finmathly.registry.security.SecurityRepository;
import jakarta.persistence.EntityManager;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.Message;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** The relay against PostgreSQL and the stand-in for SQS of the environment. */
@SpringBootTest
@Transactional
class OutboxRelayIT {

    private static final String SECURITY_SNAPSHOT = "{ \"securityId\": \"0192f4a1-7c3e-7b2a-9d41-5e8f2c6a1b03\", \"version\": 1 }";
    private static final String VALUE_SNAPSHOT = "{ \"indexId\": \"0192f4a0-3b1d-7e5c-8a27-4d6f9e1c2b84\", \"version\": 1 }";

    @Autowired
    private OutboxRelay relay;

    @Autowired
    private SqsClient sqs;

    @Value("${finmathly.sqs.queue-url}")
    private String queueUrl;

    @Autowired
    private ModalityRepository modalities;

    @Autowired
    private IndexRepository indexes;

    @Autowired
    private IndexValueRepository indexValues;

    @Autowired
    private IndexValueHistoryRepository valueHistory;

    @Autowired
    private SecurityRepository securities;

    @Autowired
    private SecurityHistoryRepository securityHistory;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private TransactionOperations transaction;

    @Autowired
    private JsonMapper json;

    @BeforeEach
    void emptyTheQueueOfTheTests() {
        sqs.createQueue(queue -> queue.queueName(queueUrl.substring(queueUrl.lastIndexOf('/') + 1)));
        sqs.purgeQueue(queue -> queue.queueUrl(queueUrl));
    }

    private IndexValueHistory aPendingVersionOfAValue() {
        Index ipca = indexes.save(new Index("IPCA", "IPCA", IndexValueType.MONTHLY_INDEX_NUMBER));
        IndexValue april = indexValues.save(new IndexValue(ipca, LocalDate.of(2026, 4, 1), new BigDecimal("7596.09"), Clock.systemUTC()));
        return valueHistory.saveAndFlush(new IndexValueHistory(april, VALUE_SNAPSHOT));
    }

    private SecurityHistory aPendingVersionOfASecurity() {
        Modality ntnB = modalities.save(Modalities.ntnB());
        Index igpM = indexes.save(new Index("IGP-M", "IGP-M", IndexValueType.MONTHLY_INDEX_NUMBER));
        Security security = securities.save(new Security(Securities.ntnB2031(ntnB, igpM).build()));
        return securityHistory.saveAndFlush(new SecurityHistory(security, SECURITY_SNAPSHOT));
    }

    private List<JsonNode> messagesOfTheQueue() {
        return sqs.receiveMessage(queue -> queue.queueUrl(queueUrl).maxNumberOfMessages(10).waitTimeSeconds(1)).messages().stream()
                .map(Message::body)
                .map(json::readTree)
                .toList();
    }

    @Test
    void aRoundPublishesThePendingSnapshotsOfBothOutboxesAndMarksThemAsTheSystem() {
        IndexValueHistory value = aPendingVersionOfAValue();
        SecurityHistory security = aPendingVersionOfASecurity();
        entityManager.clear();

        relay.round();
        entityManager.flush();
        entityManager.clear();

        assertThat(messagesOfTheQueue()).containsExactlyInAnyOrder(json.readTree(SECURITY_SNAPSHOT), json.readTree(VALUE_SNAPSHOT));
        assertThat(valueHistory.findById(value.getId()).orElseThrow()).satisfies(published -> {
            assertThat(published.getPublishedAt()).isNotNull();
            assertThat(published.getUpdatedBy()).isEqualTo("system");
        });
        assertThat(securityHistory.findById(security.getId()).orElseThrow().getPublishedAt()).isNotNull();
    }

    @Test
    void aRowAlreadyPublishedIsNotPublishedAgain() {
        aPendingVersionOfAValue();

        relay.round();
        relay.round();

        assertThat(messagesOfTheQueue()).hasSize(1);
        assertThat(valueHistory.findPendingToPublish(10)).isEmpty();
    }

    /** Two relays, each in a transaction of its own, so the rows are saved for both to see. */
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void aRelaySkipsTheRowsThatAnotherRelayHolds() throws Exception {
        IndexValueHistory pending = transaction.execute(status -> aPendingVersionOfAValue());
        CountDownLatch held = new CountDownLatch(1);
        CountDownLatch released = new CountDownLatch(1);
        ExecutorService anotherRelay = Executors.newSingleThreadExecutor();

        try {
            Future<Integer> rowsOfTheOther = anotherRelay.submit(() -> transaction.execute(status -> {
                int rows = valueHistory.findPendingToPublish(10).size();
                held.countDown();
                await(released);
                return rows;
            }));
            assertThat(held.await(10, TimeUnit.SECONDS)).isTrue();

            int rowsLeftForThisOne = transaction.execute(status -> valueHistory.findPendingToPublish(10).size());
            assertThat(rowsLeftForThisOne).isZero();

            released.countDown();
            assertThat(rowsOfTheOther.get(10, TimeUnit.SECONDS)).isEqualTo(1);
        } finally {
            released.countDown();
            anotherRelay.shutdown();
            IndexValue value = pending.getIndexValue();
            valueHistory.deleteById(pending.getId());
            indexValues.deleteById(value.getId());
            indexes.deleteById(value.getIndex().getId());
        }
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await(10, TimeUnit.SECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}
