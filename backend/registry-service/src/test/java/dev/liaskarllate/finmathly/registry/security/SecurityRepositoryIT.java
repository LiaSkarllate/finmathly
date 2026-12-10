package dev.liaskarllate.finmathly.registry.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import dev.liaskarllate.finmathly.registry.index.Index;
import dev.liaskarllate.finmathly.registry.index.IndexRepository;
import dev.liaskarllate.finmathly.registry.index.IndexValueType;
import dev.liaskarllate.finmathly.registry.modality.EventType;
import dev.liaskarllate.finmathly.registry.modality.Modalities;
import dev.liaskarllate.finmathly.registry.modality.Modality;
import dev.liaskarllate.finmathly.registry.modality.ModalityRepository;
import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
class SecurityRepositoryIT {

    @Autowired
    private SecurityRepository securities;

    @Autowired
    private SecurityHistoryRepository history;

    @Autowired
    private ModalityRepository modalities;

    @Autowired
    private IndexRepository indexes;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private EntityManager entityManager;

    private Security ntnB2031;

    @BeforeEach
    void saveTheNtnB2031() {
        Modality ntnB = modalities.saveAndFlush(Modalities.ntnB());
        Index ipca = indexes.saveAndFlush(new Index("IPCA", "IPCA", IndexValueType.MONTHLY_INDEX_NUMBER));
        ntnB2031 = securities.saveAndFlush(new Security(Securities.ntnB2031(ntnB, ipca).build()));
        entityManager.clear();
    }

    @Test
    void readsBackEveryAttributeOfASecurityAsTheUserTypedIt() {
        SecurityAttributes stored = securities.findById(ntnB2031.getId()).orElseThrow().getAttributes();

        assertThat(stored.code()).isEqualTo("NTN-B-150531");
        assertThat(stored.modality().getCode()).isEqualTo("NTN-B");
        assertThat(stored.index().getCode()).isEqualTo("IPCA");
        assertThat(stored.faceValueAtIssue()).isEqualTo(new BigDecimal("1000.00"));
        assertThat(stored.contractualRate()).isEqualTo(new BigDecimal("0.06"));
        assertThat(stored.indexPercentage()).isEqualTo(new BigDecimal("1.00"));
        assertThat(stored.adjustmentStartDate()).isEqualTo(LocalDate.of(2000, 7, 15));
        assertThat(stored.amortizationBase()).isNull();
    }

    @Test
    void storesTheEventScheduleWithItsSecurityAndReadsItInDateOrder() {
        SecurityAttributes stored = securities.findById(ntnB2031.getId()).orElseThrow().getAttributes();

        assertThat(stored.eventSchedule().events()).hasSize(10)
                .allMatch(event -> event.getEventType() == EventType.INTEREST_PAYMENT)
                .allMatch(event -> event.getAmortizationFraction() == null);
        assertThat(stored.eventSchedule().events()).extracting(Event::getEventDate)
                .isSorted()
                .startsWith(LocalDate.of(2026, 5, 15))
                .endsWith(LocalDate.of(2030, 11, 15));
    }

    @Test
    void startsTheVersionOfASecurityAtOne() {
        assertThat(ntnB2031.getVersion()).isEqualTo(1);
    }

    @Test
    void storesTheSnapshotOfAVersionAsJsonAndLeavesItPendingPublication() {
        Security security = securities.findById(ntnB2031.getId()).orElseThrow();
        SecurityHistory row = history.saveAndFlush(new SecurityHistory(security, "{\"code\": \"NTN-B-150531\", \"version\": 1}"));
        entityManager.clear();

        SecurityHistory stored = history.findById(row.getId()).orElseThrow();
        assertThat(stored.getVersion()).isEqualTo(1);
        assertThat(stored.getPublishedAt()).isNull();
        assertThat(jdbc.queryForObject("SELECT snapshot ->> 'code' FROM security_history WHERE id = ?", String.class, row.getId()))
                .isEqualTo("NTN-B-150531");
    }
}
