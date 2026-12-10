package dev.liaskarllate.finmathly.registry.modality;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
class ModalityRepositoryIT {

    @Autowired
    private ModalityRepository modalities;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private EntityManager entityManager;

    private Modality reloaded(Modality modality) {
        entityManager.clear();
        return modalities.findById(modality.getId()).orElseThrow();
    }

    @Test
    void readsBackEveryRuleOfAModality() {
        Modality modality = modalities.saveAndFlush(Modalities.ntnB());

        assertThat(reloaded(modality).getRules()).isEqualTo(Modalities.NTN_B_RULES);
    }

    @Test
    void keepsARuleThatDoesNotApplyAsNull() {
        Modality modality = modalities.saveAndFlush(Modalities.ltn());

        assertThat(reloaded(modality).getRules()).isEqualTo(Modalities.LTN_RULES);
    }

    @Test
    void storesEachEnumerationAndEachConventionAsText() {
        Modality modality = modalities.saveAndFlush(Modalities.ntnB());

        assertThat(jdbc.queryForMap("SELECT category, index_factor_application, contractual_rate_day_count_convention,"
                + " intermediate_cut_rule FROM modality WHERE id = ?", modality.getId()))
                .containsEntry("category", "HYBRID")
                .containsEntry("index_factor_application", "OUTSTANDING_FACE_VALUE")
                .containsEntry("contractual_rate_day_count_convention", "BUSINESS_SEMIANNUAL")
                .containsEntry("intermediate_cut_rule", "TRUNCATE");
    }

    @Test
    void startsTheVersionAtOneAndIncreasesItByOneOnAChange() {
        Modality modality = modalities.saveAndFlush(Modalities.ntnB());
        assertThat(modality.getVersion()).isEqualTo(1);

        modality.replace("NTN-B", "NTN-B Principal", Modalities.NTN_B_RULES);
        modalities.saveAndFlush(modality);

        assertThat(modality.getVersion()).isEqualTo(2);
    }

    @Test
    void keepsTheVersionWhenAChangeChangesNothing() {
        Modality modality = modalities.saveAndFlush(Modalities.ntnB());

        modality.replace("NTN-B", "NTN-B", Modalities.NTN_B_RULES);
        modalities.saveAndFlush(modality);

        assertThat(modality.getVersion()).isEqualTo(1);
    }
}
