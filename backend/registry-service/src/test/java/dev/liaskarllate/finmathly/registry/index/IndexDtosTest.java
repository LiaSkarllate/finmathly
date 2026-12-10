package dev.liaskarllate.finmathly.registry.index;

import static dev.liaskarllate.finmathly.registry.api.Enums.sameName;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import dev.liaskarllate.finmathly.registry.api.model.IndexDto;
import dev.liaskarllate.finmathly.registry.api.model.IndexInputDto;
import dev.liaskarllate.finmathly.registry.api.model.IndexValueTypeDto;

class IndexDtosTest {

    @Test
    void theValueTypeOfAnIndexIsTheSameAfterTheTripThroughItsBody() {
        Index ipca = new Index("IPCA", "IPCA", IndexValueType.MONTHLY_INDEX_NUMBER);

        IndexDto body = IndexDtos.bodyOf(ipca, true, LocalDate.of(2026, 10, 1));

        assertThat(body.getLocked()).isTrue();
        assertThat(body.getLatestReferenceDate()).isEqualTo(LocalDate.of(2026, 10, 1));
        assertThat(IndexDtos.valueTypeOf(new IndexInputDto("IPCA", "IPCA", body.getValueType())))
                .isEqualTo(IndexValueType.MONTHLY_INDEX_NUMBER);
    }

    @Test
    void everyIndexValueTypeHasItsTwinOnTheOtherSideOfTheContract() {
        assertThat(IndexValueTypeDto.values())
                .allSatisfy(value -> assertThat(sameName(IndexValueType.class, value)).isNotNull());
        assertThat(IndexValueType.values())
                .allSatisfy(value -> assertThat(sameName(IndexValueTypeDto.class, value)).isNotNull());
    }
}
