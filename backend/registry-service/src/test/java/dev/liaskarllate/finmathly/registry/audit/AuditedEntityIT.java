package dev.liaskarllate.finmathly.registry.audit;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.temporal.ChronoUnit;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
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

    @AfterEach
    void forgetTheUser() {
        SecurityContextHolder.clearContext();
    }

    private Modality savedModality() {
        return modalities.saveAndFlush(Modalities.ntnB());
    }

    @Test
    void generatesAUuidVersion7AsTheId() {
        assertThat(savedModality().getId().version()).isEqualTo(7);
    }

    @Test
    void recordsTheSystemAsTheAuthorOfAChangeThatNoCallMakes() {
        Modality modality = savedModality();

        assertThat(modality.getCreatedBy()).isEqualTo(AuditingConfiguration.SYSTEM_USER);
        assertThat(modality.getUpdatedBy()).isEqualTo(AuditingConfiguration.SYSTEM_USER);
        assertThat(modality.getUpdatedAt()).isEqualTo(modality.getCreatedAt());
    }

    @Test
    void recordsTheUserOfTheAccessTokenAsTheAuthorOfAChange() {
        Jwt token = Jwt.withTokenValue("token").header("alg", "RS256").subject("6f1c7a52").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(token, List.of(), "maria"));

        Modality modality = savedModality();

        assertThat(modality.getCreatedBy()).isEqualTo("maria");
        assertThat(modality.getUpdatedBy()).isEqualTo("maria");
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
