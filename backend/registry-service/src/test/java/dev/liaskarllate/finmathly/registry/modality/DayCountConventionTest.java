package dev.liaskarllate.finmathly.registry.modality;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class DayCountConventionTest {

    @Test
    void findsAConventionWithAFixedBaseOrWithAPeriodBaseByItsName() {
        assertThat(DayCountConvention.named("ACTUAL_365")).isEqualTo(DaysOverFixedBase.ACTUAL_365);
        assertThat(DayCountConvention.named("BUSINESS_SEMIANNUAL")).isEqualTo(DaysOverPeriodBase.BUSINESS_SEMIANNUAL);
    }

    @Test
    void rejectsANameThatNoConventionHas() {
        assertThatThrownBy(() -> DayCountConvention.named("THIRTY_360"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("THIRTY_360");
    }

    @Test
    void theConventionsOfTheTwoKindsNeverShareAName() {
        assertThat(Stream.of(DaysOverFixedBase.values()).map(Enum::name))
                .doesNotContainAnyElementsOf(Stream.of(DaysOverPeriodBase.values()).map(Enum::name).toList());
    }
}
