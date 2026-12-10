package dev.liaskarllate.finmathly.calculation.price;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import dev.liaskarllate.finmathly.calculation.access.Callers;
import dev.liaskarllate.finmathly.calculation.index.IndexValue;
import dev.liaskarllate.finmathly.calculation.index.IndexValueType;
import dev.liaskarllate.finmathly.calculation.index.IndexValueWriter;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshotWriter;
import dev.liaskarllate.finmathly.calculation.security.SecuritySnapshots;
import dev.liaskarllate.finmathly.calculation.storage.TestTables;

@SpringBootTest
@AutoConfigureMockMvc
class PricesApiIT {

    private static final String SECURITIES = "/calculation/securities";
    private static final String PRICES = "/calculation/securities/{securityId}/prices";

    // The id of the security and the time of the calculation in the price that the frontend shows as its sample.
    private static final UUID NTN_F_2035 = UUID.fromString("0192f4a0-0000-7000-8000-000000003002");
    private static final Instant TIME_OF_THE_SAMPLE = Instant.parse("2026-11-30T21:00:00Z");

    @TestConfiguration
    static class TimeOfTheSample {

        @Bean
        @Primary
        Clock clockOfTheSample() {
            return Clock.fixed(TIME_OF_THE_SAMPLE, ZoneOffset.UTC);
        }
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ApplicationContext context;

    @Autowired
    private SecuritySnapshotWriter securitySnapshots;

    @Autowired
    private IndexValueWriter indexValues;

    @BeforeEach
    void emptyTheTables() {
        TestTables.emptyAll(context);
    }

    private ResultActions read(MockHttpServletRequestBuilder call) throws Exception {
        return mvc.perform(call.with(Callers.calculator()));
    }

    // The sample of frontend/src/screens/entry/sample.json, copied as it is.
    private static String priceThatTheFrontendShowsAsItsSample() throws IOException {
        try (InputStream sample = PricesApiIT.class.getResourceAsStream("/prices/ntn-f-2035.json")) {
            return new String(sample.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void answersThePriceThatTheFrontendShowsAsItsSampleFieldByField() throws Exception {
        securitySnapshots.saveIfNewer(SecuritySnapshots.ntnF2035().withId(NTN_F_2035).build());

        read(get(PRICES, NTN_F_2035).queryParam("calculationDate", "2026-11-30").queryParam("marketRate", "0.1425"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(priceThatTheFrontendShowsAsItsSample(), JsonCompareMode.STRICT));
    }

    @Test
    void withoutAMarketRateOnlyTheParUnitPriceComes() throws Exception {
        securitySnapshots.saveIfNewer(SecuritySnapshots.ntnF2035().withId(NTN_F_2035).build());

        read(get(PRICES, NTN_F_2035).queryParam("calculationDate", "2026-11-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.parUnitPrice").value("1039.796104"))
                .andExpect(jsonPath("$.marketRate", nullValue()))
                .andExpect(jsonPath("$.unitPrice", nullValue()))
                .andExpect(jsonPath("$.reading", nullValue()))
                .andExpect(jsonPath("$.paymentSchedule", hasSize(0)))
                .andExpect(jsonPath("$.marketRateDayCountConvention", nullValue()))
                .andExpect(jsonPath("$.parUnitPriceComponents.rateFactor").value("1.03979610448219"));
    }

    @Test
    void aSecurityWhoseSnapshotNeverArrivedIs404() throws Exception {
        read(get(PRICES, NTN_F_2035).queryParam("calculationDate", "2026-11-30"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/not-found"));
    }

    @Test
    void aCalculationDateOnTheMaturityDateIs422WithTheFieldsOfItsReason() throws Exception {
        securitySnapshots.saveIfNewer(SecuritySnapshots.ntnF2035().withId(NTN_F_2035).build());

        read(get(PRICES, NTN_F_2035).queryParam("calculationDate", "2035-01-01").queryParam("marketRate", "0.1425"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/calculation-date-not-before-maturity"))
                .andExpect(jsonPath("$.securityCode").value("NTN-F-010135"))
                .andExpect(jsonPath("$.calculationDate").value("2035-01-01"))
                .andExpect(jsonPath("$.maturityDate").value("2035-01-01"));
    }

    @Test
    void aMarketRateWrittenWithACommaIs400() throws Exception {
        read(get(PRICES, NTN_F_2035).queryParam("calculationDate", "2026-11-30").queryParam("marketRate", "0,1425"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/problems/invalid-request"))
                .andExpect(jsonPath("$.errors[0].field").value("marketRate"))
                .andExpect(jsonPath("$.errors[0].reason").value("FORMAT"));
    }

    @Test
    void listsTheSecuritiesInTheOrderOfTheirCodeEachWithItsModalityAndItsIndex() throws Exception {
        securitySnapshots.saveIfNewer(SecuritySnapshots.ntnB2031().build());
        securitySnapshots.saveIfNewer(SecuritySnapshots.ltn2029().withId(UUID.randomUUID()).build());
        indexValues.saveIfNewer(new IndexValue(SecuritySnapshots.IPCA, "IPCA", LocalDate.of(2026, 3, 1), IndexValueType.MONTHLY_INDEX_NUMBER,
                new BigDecimal("7550.00"), 1));
        indexValues.saveIfNewer(new IndexValue(SecuritySnapshots.IPCA, "IPCA", LocalDate.of(2026, 4, 1), IndexValueType.MONTHLY_INDEX_NUMBER,
                new BigDecimal("7596.09"), 1));

        read(get(SECURITIES))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.items[0].code").value("LTN-010129"))
                .andExpect(jsonPath("$.items[0].contractualRate", nullValue()))
                .andExpect(jsonPath("$.items[0].index", nullValue()))
                .andExpect(jsonPath("$.items[0].modality.code").value("LTN"))
                .andExpect(jsonPath("$.items[0].modality.marketRateDayCountConvention").value("BUSINESS_252"))
                .andExpect(jsonPath("$.items[1].id").value("0192f4a1-7c3e-7b2a-9d41-5e8f2c6a1b03"))
                .andExpect(jsonPath("$.items[1].code").value("NTN-B-150531"))
                .andExpect(jsonPath("$.items[1].name").value("NTN-B May 2031"))
                .andExpect(jsonPath("$.items[1].version").value(1))
                .andExpect(jsonPath("$.items[1].maturityDate").value("2031-05-15"))
                .andExpect(jsonPath("$.items[1].contractualRate").value("0.06"))
                .andExpect(jsonPath("$.items[1].indexPercentage").value("1.00"))
                .andExpect(jsonPath("$.items[1].modality.code").value("NTN-B"))
                .andExpect(jsonPath("$.items[1].modality.category").value("HYBRID"))
                .andExpect(jsonPath("$.items[1].modality.hasContractualRate").value(true))
                .andExpect(jsonPath("$.items[1].modality.contractualRateDayCountConvention").value("BUSINESS_SEMIANNUAL"))
                .andExpect(jsonPath("$.items[1].modality.marketRateDayCountConvention", nullValue()))
                .andExpect(jsonPath("$.items[1].index.id").value(SecuritySnapshots.IPCA.toString()))
                .andExpect(jsonPath("$.items[1].index.code").value("IPCA"))
                .andExpect(jsonPath("$.items[1].index.valueType").value("MONTHLY_INDEX_NUMBER"))
                .andExpect(jsonPath("$.items[1].index.latestReferenceDate").value("2026-04-01"));
    }

    @Test
    void theListIsEmptyBeforeAnySnapshotArrives() throws Exception {
        read(get(SECURITIES)).andExpect(status().isOk()).andExpect(jsonPath("$.items", hasSize(0)));
    }

    @Test
    void bothPathsNeedTheScopeOfTheCalculation() throws Exception {
        mvc.perform(get(SECURITIES)).andExpect(status().isUnauthorized());
        mvc.perform(get(SECURITIES).with(Callers.registrarWithoutTheScopeOfTheCalculation())).andExpect(status().isForbidden());
        mvc.perform(get(PRICES, NTN_F_2035).queryParam("calculationDate", "2026-11-30")
                .with(Callers.registrarWithoutTheScopeOfTheCalculation())).andExpect(status().isForbidden());
    }
}
