package dev.liaskarllate.finmathly.registry.version;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.math.BigInteger;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.registry.modality.Modalities;

class VersionedEntityTest {

    private final VersionedEntity record = Modalities.ntnB();

    @Test
    void aNewRecordIsAtVersion1() {
        assertThat(record.getVersion()).isEqualTo(1);
    }

    @Test
    void acceptsAChangeMadeOverTheCurrentVersion() {
        assertThatCode(() -> record.requireVersion(BigInteger.ONE)).doesNotThrowAnyException();
    }

    @Test
    void refusesAChangeMadeOverAnotherVersionAndNamesBothVersions() {
        assertThatExceptionOfType(VersionConflictException.class)
                .isThrownBy(() -> record.requireVersion(BigInteger.TWO))
                .satisfies(conflict -> {
                    assertThat(conflict.getReadVersion()).isEqualTo(BigInteger.TWO);
                    assertThat(conflict.getCurrentVersion()).isEqualTo(1);
                });
    }

    @Test
    void refusesAVersionLargerThanAnyThatARecordReaches() {
        BigInteger neverReached = new BigInteger("99999999999999999999");

        assertThatExceptionOfType(VersionConflictException.class)
                .isThrownBy(() -> record.requireVersion(neverReached))
                .satisfies(conflict -> assertThat(conflict.getReadVersion()).isEqualTo(neverReached));
    }
}
