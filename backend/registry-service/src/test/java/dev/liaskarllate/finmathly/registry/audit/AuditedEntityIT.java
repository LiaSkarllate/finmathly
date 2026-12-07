package dev.liaskarllate.finmathly.registry.audit;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import dev.liaskarllate.finmathly.registry.modality.Modalities;
import dev.liaskarllate.finmathly.registry.modality.Modality;
import dev.liaskarllate.finmathly.registry.modality.ModalityRepository;
import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
class AuditedEntityIT {

    @Autowired
    private ModalityRepository modalities;

    @Autowired
    private EntityManager entityManager;

    private Modality savedModality() {
        return modalities.saveAndFlush(Modalities.ntnB());
    }

    @Test
    void generatesAUuidVersion7AsTheId() {
        assertThat(savedModality().getId().version()).isEqualTo(7);
    }

    @Test
    void recordsWhenAndByWhomARowWasCreated() {
        Modality modality = savedModality();

        assertThat(modality.getCreatedBy()).isEqualTo(AuditingConfiguration.SYSTEM_USER);
        assertThat(modality.getUpdatedBy()).isEqualTo(AuditingConfiguration.SYSTEM_USER);
        assertThat(modality.getUpdatedAt()).isEqualTo(modality.getCreatedAt());
    }

    @Test
    void recordsWhenARowWasLastChangedAndKeepsWhenItWasCreated() {
        Modality modality = savedModality();
        var createdAt = modality.getCreatedAt();

        modality.replace("NTN-B", "NTN-B Principal", Modalities.NTN_B_RULES);
        modalities.saveAndFlush(modality);

        assertThat(modality.getCreatedAt()).isEqualTo(createdAt);
        assertThat(modality.getUpdatedAt()).isAfterOrEqualTo(createdAt);
    }

    @Test
    void producesATimeInMicrosecondsSoThatTheValueReadBackIsTheSame() {
        Modality modality = savedModality();
        var createdAt = modality.getCreatedAt();
        entityManager.clear();

        assertThat(createdAt).isEqualTo(createdAt.truncatedTo(ChronoUnit.MICROS));
        assertThat(modalities.findById(modality.getId()).orElseThrow().getCreatedAt()).isEqualTo(createdAt);
    }
}
