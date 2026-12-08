package dev.liaskarllate.finmathly.registry.outbox;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.transaction.annotation.Transactional;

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

/**
 * The republishing routine of README 3.4.4, the script that a person runs
 * against the registry database, here against PostgreSQL and the stand-in
 * for SQS of the environment.
 */
@SpringBootTest
@Transactional
class RepublishingRoutineIT {

    private static final String SECURITY_AT_VERSION_1 = "{ \"securityId\": \"0192f4a1-7c3e-7b2a-9d41-5e8f2c6a1b03\", \"version\": 1 }";
    private static final String APRIL_AT_VERSION_1 = "{ \"referenceDate\": \"2026-04-01\", \"value\": \"7596.09\", \"version\": 1 }";
    private static final String APRIL_AT_VERSION_2 = "{ \"referenceDate\": \"2026-04-01\", \"value\": \"7596.10\", \"version\": 2 }";
    private static final String MAY_AT_VERSION_1 = "{ \"referenceDate\": \"2026-05-01\", \"value\": \"7625.72\", \"version\": 1 }";

    @Autowired
    private OutboxRelay relay;

    @Autowired
    private DataSource dataSource;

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
    private JsonMapper json;

    @BeforeEach
    void emptyTheQueueOfTheTests() {
        sqs.createQueue(queue -> queue.queueName(queueUrl.substring(queueUrl.lastIndexOf('/') + 1)));
        sqs.purgeQueue(queue -> queue.queueUrl(queueUrl));
    }

    private void aSecurityAtOneVersionAndTwoIndexValuesOneOfThemCorrected() {
        Index ipca = indexes.save(new Index("IPCA", "IPCA", IndexValueType.MONTHLY_INDEX_NUMBER));
        IndexValue april = indexValues.saveAndFlush(new IndexValue(ipca, LocalDate.of(2026, 4, 1), new BigDecimal("7596.09"), Clock.systemUTC()));
        valueHistory.saveAndFlush(new IndexValueHistory(april, APRIL_AT_VERSION_1));
        april.correct(new BigDecimal("7596.10"));
        indexValues.saveAndFlush(april);
        valueHistory.saveAndFlush(new IndexValueHistory(april, APRIL_AT_VERSION_2));
        IndexValue may = indexValues.saveAndFlush(new IndexValue(ipca, LocalDate.of(2026, 5, 1), new BigDecimal("7625.72"), Clock.systemUTC()));
        valueHistory.saveAndFlush(new IndexValueHistory(may, MAY_AT_VERSION_1));

        Modality ntnB = modalities.save(Modalities.ntnB());
        Security security = securities.save(new Security(Securities.ntnB2031(ntnB, ipca).build()));
        securityHistory.saveAndFlush(new SecurityHistory(security, SECURITY_AT_VERSION_1));
    }

    private void runTheRoutine() {
        entityManager.flush();
        entityManager.clear();
        new ResourceDatabasePopulator(new ClassPathResource("db/routine/republish_latest_versions.sql")).execute(dataSource);
    }

    private List<JsonNode> messagesOfTheQueue() {
        return sqs.receiveMessage(queue -> queue.queueUrl(queueUrl).maxNumberOfMessages(10).waitTimeSeconds(1)).messages().stream()
                .map(Message::body)
                .map(json::readTree)
                .toList();
    }

    @Test
    void theRelaySendsAgainTheLatestVersionOfEachSecurityAndIndexValueAndNoOlderOne() {
        aSecurityAtOneVersionAndTwoIndexValuesOneOfThemCorrected();
        relay.round();
        sqs.purgeQueue(queue -> queue.queueUrl(queueUrl));

        runTheRoutine();
        relay.round();

        assertThat(messagesOfTheQueue()).containsExactlyInAnyOrder(json.readTree(SECURITY_AT_VERSION_1), json.readTree(APRIL_AT_VERSION_2),
                json.readTree(MAY_AT_VERSION_1));
    }

    @Test
    void aSecondRunBeforeTheRelayPublishesChangesNothing() {
        aSecurityAtOneVersionAndTwoIndexValuesOneOfThemCorrected();
        relay.round();
        sqs.purgeQueue(queue -> queue.queueUrl(queueUrl));

        runTheRoutine();
        runTheRoutine();

        assertThat(valueHistory.findPendingToPublish(10)).hasSize(2);
        assertThat(securityHistory.findPendingToPublish(10)).hasSize(1);
    }
}
