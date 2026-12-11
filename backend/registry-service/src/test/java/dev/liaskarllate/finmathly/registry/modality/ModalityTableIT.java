package dev.liaskarllate.finmathly.registry.modality;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import dev.liaskarllate.finmathly.registry.Row;

@SpringBootTest
@Transactional
class ModalityTableIT {

    @Autowired
    private JdbcTemplate jdbc;

    private static Row floatingRate() {
        return Row.modality().with("category", "FLOATING_RATE").with("index_factor_application", "RATE_FACTOR")
                .with("has_contractual_rate", false).with("contractual_rate_day_count_convention", null)
                .with("market_rate_day_count_convention", null);
    }

    private static Row hybrid() {
        return Row.modality().with("category", "HYBRID").with("index_factor_application", "OUTSTANDING_FACE_VALUE")
                .with("market_rate_day_count_convention", null);
    }

    private void assertRefused(Row row, String constraint) {
        assertThatThrownBy(() -> row.insertInto(jdbc))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("\"" + constraint + "\"");
    }

    @Test
    void acceptsAModalityOfEachCategory() {
        assertThatCode(() -> {
            Row.modality().with("code", "FIXED").insertInto(jdbc);
            floatingRate().with("code", "FLOATING").insertInto(jdbc);
            hybrid().with("code", "HYBRID").insertInto(jdbc);
        }).doesNotThrowAnyException();
    }

    @Test
    void refusesAnUnknownValueOfAnEnumeration() {
        assertRefused(Row.modality().with("category", "INFLATION_LINKED"), "modality_category_check");
    }

    @Test
    void refusesAnIndexFactorApplicationInAFixedRateModality() {
        assertRefused(Row.modality().with("index_factor_application", "RATE_FACTOR"),
                "modality_index_factor_application_by_category_check");
    }

    @Test
    void refusesAFloatingRateOrHybridModalityWithoutAnIndexFactorApplication() {
        assertRefused(hybrid().with("index_factor_application", null),
                "modality_index_factor_application_by_category_check");
    }

    @Test
    void refusesAFloatingRateModalityWithAContractualRate() {
        assertRefused(floatingRate().with("has_contractual_rate", true)
                .with("contractual_rate_day_count_convention", "BUSINESS_252"),
                "modality_has_contractual_rate_by_category_check");
    }

    @Test
    void refusesAHybridModalityWithoutAContractualRate() {
        assertRefused(hybrid().with("has_contractual_rate", false).with("contractual_rate_day_count_convention", null),
                "modality_has_contractual_rate_by_category_check");
    }

    @Test
    void refusesAnInterestPaymentInAFixedRateModalityWithoutAContractualRate() {
        assertRefused(Row.modality().with("has_contractual_rate", false)
                .with("contractual_rate_day_count_convention", null),
                "modality_source_of_interest_check");
    }

    @Test
    void refusesAnAmortizationInAFixedRateModalityWithoutAContractualRate() {
        assertRefused(Row.modality().with("has_contractual_rate", false)
                .with("contractual_rate_day_count_convention", null)
                .with("allows_interest_payment", false).with("allows_amortization", true),
                "modality_contractual_remuneration_check");
    }

    @Test
    void acceptsAnAmortizationWhenTheIndexFactorMultipliesTheOutstandingFaceValue() {
        assertThatCode(() -> floatingRate().with("index_factor_application", "OUTSTANDING_FACE_VALUE")
                .with("allows_interest_payment", false).with("allows_amortization", true).insertInto(jdbc))
                .doesNotThrowAnyException();
    }

    @Test
    void refusesAnInterestCapitalizationWhenTheIndexFactorMultipliesTheOutstandingFaceValue() {
        assertRefused(floatingRate().with("index_factor_application", "OUTSTANDING_FACE_VALUE")
                .with("allows_interest_payment", false).with("allows_interest_capitalization", true),
                "modality_source_of_interest_check");
    }

    @Test
    void acceptsInterestEventsWhenTheIndexFactorMultipliesTheRateFactor() {
        assertThatCode(() -> floatingRate().with("allows_interest_capitalization", true).insertInto(jdbc))
                .doesNotThrowAnyException();
    }

    @Test
    void refusesAConventionOfTheContractualRateWithoutAContractualRate() {
        assertRefused(floatingRate().with("contractual_rate_day_count_convention", "BUSINESS_252"),
                "modality_contractual_rate_day_count_convention_presence_check");
    }

    @Test
    void refusesAContractualRateWithoutItsConvention() {
        assertRefused(Row.modality().with("contractual_rate_day_count_convention", null),
                "modality_contractual_rate_day_count_convention_presence_check");
    }

    @Test
    void refusesAConventionOfTheMarketRateWithAPeriodBase() {
        assertRefused(Row.modality().with("market_rate_day_count_convention", "BUSINESS_SEMIANNUAL"),
                "modality_market_rate_day_count_convention_check");
    }

    @Test
    void refusesAConventionOfTheMarketRateOutsideAFixedRateModality() {
        assertRefused(hybrid().with("market_rate_day_count_convention", "BUSINESS_252"),
                "modality_market_rate_day_count_convention_presence_check");
    }

    @Test
    void refusesAFixedRateModalityWithoutAConventionOfTheMarketRate() {
        assertRefused(Row.modality().with("market_rate_day_count_convention", null),
                "modality_market_rate_day_count_convention_presence_check");
    }

    @Test
    void refusesAnInputLimitBelowTwoDecimalPlaces() {
        assertRefused(Row.modality().with("input_decimal_places", 1), "modality_input_decimal_places_check");
    }

    @Test
    void acceptsAModalityWithoutAnInputLimit() {
        assertThatCode(() -> Row.modality().with("input_decimal_places", null).insertInto(jdbc))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(strings = { "intermediate", "output" })
    void refusesACutRuleWithoutItsDecimalPlaces(String stage) {
        assertRefused(Row.modality().with(stage + "_decimal_places", null), "modality_" + stage + "_decimal_places_check");
    }

    @ParameterizedTest
    @ValueSource(strings = { "intermediate", "output" })
    void refusesDecimalPlacesForAValueLeftUncut(String stage) {
        assertRefused(Row.modality().with(stage + "_cut_rule", "NONE"), "modality_" + stage + "_decimal_places_check");
    }

    @ParameterizedTest
    @ValueSource(strings = { "intermediate", "output" })
    void refusesNegativeDecimalPlaces(String stage) {
        assertRefused(Row.modality().with(stage + "_decimal_places", -1), "modality_" + stage + "_decimal_places_check");
    }

    @ParameterizedTest
    @ValueSource(strings = { "intermediate", "output" })
    void refusesMoreDecimalPlacesThanTheWorkingPrecisionOfACalculation(String stage) {
        assertThatCode(() -> Row.modality().with(stage + "_decimal_places", 34).insertInto(jdbc)).doesNotThrowAnyException();
        assertRefused(Row.modality().with("code", "OTHER").with(stage + "_decimal_places", 35),
                "modality_" + stage + "_decimal_places_check");
    }
}
