package dev.liaskarllate.finmathly.registry.security;

import static dev.liaskarllate.finmathly.registry.access.Callers.reader;
import static dev.liaskarllate.finmathly.registry.access.Callers.registrar;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;

import dev.liaskarllate.finmathly.registry.EmptyTables;
import dev.liaskarllate.finmathly.registry.index.Index;
import dev.liaskarllate.finmathly.registry.index.IndexRepository;
import dev.liaskarllate.finmathly.registry.index.IndexValueType;
import dev.liaskarllate.finmathly.registry.modality.Category;
import dev.liaskarllate.finmathly.registry.modality.CutRule;
import dev.liaskarllate.finmathly.registry.modality.DaysOverFixedBase;
import dev.liaskarllate.finmathly.registry.modality.IndexFactorApplication;
import dev.liaskarllate.finmathly.registry.modality.Modalities;
import dev.liaskarllate.finmathly.registry.modality.Modality;
import dev.liaskarllate.finmathly.registry.modality.ModalityRepository;
import dev.liaskarllate.finmathly.registry.modality.ModalityRules;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(EmptyTables.class)
class SecuritiesApiIT {

    private static final String SECURITIES = "/registry/securities";
    private static final String NO_RECORD = "019b2f6e-7c1a-7000-8000-000000000009";
    private static final String LAST_COUPON = """
            { "eventDate": "2028-07-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null }""";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ModalityRepository modalities;

    @Autowired
    private IndexRepository indexes;

    private Modality debentures;
    private Index di;
    private String debenture;

    /** The debenture of the fixtures, as a body of the API. */
    @BeforeEach
    void registerTheModalityAndTheIndex() {
        debentures = modalities.saveAndFlush(Modalities.diDebenture());
        di = indexes.saveAndFlush(new Index("DI", "DI", IndexValueType.DAILY_RATE));
        debenture = """
                {
                  "code": "DEB-DI-150129",
                  "name": "Debenture DI + 2%% January 2029",
                  "modalityId": "%s",
                  "faceValueAtIssue": "1000.00",
                  "issueDate": "2026-01-15",
                  "compoundingStartDate": "2026-01-20",
                  "adjustmentStartDate": null,
                  "maturityDate": "2029-01-15",
                  "contractualRate": "0.02",
                  "indexId": "%s",
                  "indexPercentage": "1.00",
                  "amortizationBase": "FACE_VALUE_AT_ISSUE",
                  "events": [
                    { "eventDate": "2026-07-15", "eventType": "INTEREST_CAPITALIZATION", "amortizationFraction": null },
                    { "eventDate": "2027-01-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
                    { "eventDate": "2027-07-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
                    { "eventDate": "2028-01-15", "eventType": "AMORTIZATION", "amortizationFraction": "0.5" },
                    { "eventDate": "2028-01-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
                    %s
                  ]
                }
                """.formatted(debentures.getId(), di.getId(), LAST_COUPON);
    }

    private String coded(String code) {
        return debenture.replace("DEB-DI-150129", code);
    }

    private ResultActions register(String body) throws Exception {
        return mvc.perform(post(SECURITIES).with(registrar()).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private String pathOfTheRegistered(String body) throws Exception {
        String id = JsonPath.read(register(body).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(),
                "$.id");
        return SECURITIES + "/" + id;
    }

    private ResultActions replace(String path, String ifMatch, String body) throws Exception {
        return mvc.perform(put(path).with(registrar("ana")).header(HttpHeaders.IF_MATCH, ifMatch)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions read(String path) throws Exception {
        return mvc.perform(get(path).with(reader()));
    }

    @Test
    void registersASecurityAndAnswersWithItsPathItsVersionAndItsContract() throws Exception {
        ResultActions response = register(debenture);
        String id = JsonPath.read(response.andReturn().getResponse().getContentAsString(), "$.id");

        response.andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, SECURITIES + "/" + id))
                .andExpect(header().string(HttpHeaders.ETAG, "\"1\""))
                .andExpect(jsonPath("$.version").value(1))
                .andExpect(jsonPath("$.code").value("DEB-DI-150129"))
                .andExpect(jsonPath("$.modalityId").value(debentures.getId().toString()))
                .andExpect(jsonPath("$.indexId").value(di.getId().toString()))
                .andExpect(jsonPath("$.faceValueAtIssue").value("1000.00"))
                .andExpect(jsonPath("$.adjustmentStartDate").value(nullValue()))
                .andExpect(jsonPath("$.amortizationBase").value("FACE_VALUE_AT_ISSUE"))
                .andExpect(jsonPath("$.events").value(hasSize(6)))
                .andExpect(jsonPath("$.events[4].eventType").value("AMORTIZATION"))
                .andExpect(jsonPath("$.events[4].amortizationFraction").value("0.5"))
                .andExpect(jsonPath("$.createdBy").value("maria"))
                .andExpect(jsonPath("$.updatedAt").value(notNullValue()));
    }

    @Test
    void aSecurityRegisteredEntersItsHistoryWithItsSecuritySnapshot() throws Exception {
        String path = pathOfTheRegistered(debenture);

        read(path + "/versions")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].version").value(contains(1)))
                .andExpect(jsonPath("$.items[0].createdBy").value("maria"))
                .andExpect(jsonPath("$.items[0].publishedAt").value(nullValue()));
        read(path + "/versions/1")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(1))
                .andExpect(jsonPath("$.createdAt").value(notNullValue()))
                .andExpect(jsonPath("$.snapshot.version").value(1))
                .andExpect(jsonPath("$.snapshot.code").value("DEB-DI-150129"))
                .andExpect(jsonPath("$.snapshot.modalityCode").value("DEBENTURE-DI"))
                .andExpect(jsonPath("$.snapshot.category").value("HYBRID"))
                .andExpect(jsonPath("$.snapshot.indexCode").value("DI"))
                .andExpect(jsonPath("$.snapshot.indexValueType").value("DAILY_RATE"))
                .andExpect(jsonPath("$.snapshot.contractualRate").value("0.02"))
                .andExpect(jsonPath("$.snapshot.events").value(hasSize(6)));
    }

    @Test
    void aSecurityLocksItsModalityAndItsIndex() throws Exception {
        register(debenture);

        read("/registry/modalities/" + debentures.getId()).andExpect(jsonPath("$.locked").value(true));
        read("/registry/indexes/" + di.getId()).andExpect(jsonPath("$.locked").value(true));
    }

    @Test
    void aCodeThatAnotherSecurityHoldsIsTaken() throws Exception {
        String path = pathOfTheRegistered(debenture);

        register(debenture)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/code-taken"))
                .andExpect(jsonPath("$.securityId").value(path.substring(SECURITIES.length() + 1)));
    }

    @Test
    void aSecurityFollowsItsRulesAndThoseOfItsModality() throws Exception {
        register(debenture.replace("\"2029-01-15\"", "\"2026-01-15\""))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type").value("/problems/maturity-not-after-issue"));
        register(debenture.replace("\"0.5\"", "\"1.5\""))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type").value("/problems/amortization-fraction-out-of-range"));
        register(debenture.replace("\"FACE_VALUE_AT_ISSUE\"", "null"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type").value("/problems/amortization-base-required"));
        // The modality of the debenture has no monetary adjustment, so a debenture cannot say when one starts.
        register(debenture.replace("\"adjustmentStartDate\": null", "\"adjustmentStartDate\": \"2026-01-20\""))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type").value("/problems/adjustment-start-not-allowed"))
                .andExpect(jsonPath("$.modalityCode").value(debentures.getCode()));
    }

    @Test
    void aModalityOrAnIndexThatDoesNotExistBreaksARule() throws Exception {
        register(debenture.replace(debentures.getId().toString(), NO_RECORD))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type").value("/problems/modality-missing"));
        register(debenture.replace(di.getId().toString(), NO_RECORD))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type").value("/problems/index-missing"));
    }

    @Test
    void aMalformedSecurityIsAMalformedRequest() throws Exception {
        register(debenture.replace("\"1000.00\"", "1000.00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("faceValueAtIssue"));
        register(debenture.replace("\"AMORTIZATION\"", "\"REDEMPTION\""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("events[3].eventType"))
                .andExpect(jsonPath("$.errors[0].reason").value("ENUM"));
        register(debenture.replace(
                "{ \"eventDate\": \"2026-07-15\", \"eventType\": \"INTEREST_CAPITALIZATION\", \"amortizationFraction\": null }", "null"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("events[0]"))
                .andExpect(jsonPath("$.errors[0].reason").value("REQUIRED"));
    }

    @Test
    void aUserWhoOnlyReadsCannotRegisterASecurity() throws Exception {
        mvc.perform(post(SECURITIES).with(reader()).contentType(MediaType.APPLICATION_JSON).content(debenture))
                .andExpect(status().isForbidden());
    }

    @Test
    void readsASecurityWithItsVersion() throws Exception {
        read(pathOfTheRegistered(debenture))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ETAG, "\"1\""))
                .andExpect(jsonPath("$.name").value("Debenture DI + 2% January 2029"))
                .andExpect(jsonPath("$.events[*].eventDate").value(contains("2026-07-15", "2027-01-15", "2027-07-15",
                        "2028-01-15", "2028-01-15", "2028-07-15")));
    }

    @Test
    void aSecurityOrAVersionThatDoesNotExistAnswers404() throws Exception {
        String path = pathOfTheRegistered(debenture);

        read(SECURITIES + "/" + NO_RECORD).andExpect(status().isNotFound()).andExpect(jsonPath("$.type").value("/problems/not-found"));
        read(SECURITIES + "/" + NO_RECORD + "/versions").andExpect(status().isNotFound());
        read(path + "/versions/2").andExpect(status().isNotFound()).andExpect(jsonPath("$.type").value("/problems/not-found"));
        read(path + "/versions/0").andExpect(status().isBadRequest());
        replace(SECURITIES + "/" + NO_RECORD, "\"1\"", debenture).andExpect(status().isNotFound());
    }

    @Test
    void aChangeMakesANewVersionAndKeepsTheSnapshotOfEachOne() throws Exception {
        String path = pathOfTheRegistered(debenture);

        replace(path, "\"1\"", debenture.replace("\"0.02\"", "\"0.03\""))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ETAG, "\"2\""))
                .andExpect(jsonPath("$.contractualRate").value("0.03"))
                .andExpect(jsonPath("$.createdBy").value("maria"))
                .andExpect(jsonPath("$.updatedBy").value("ana"));

        read(path + "/versions")
                .andExpect(jsonPath("$.items[*].version").value(contains(2, 1)))
                .andExpect(jsonPath("$.items[*].createdBy").value(contains("ana", "maria")));
        read(path + "/versions/2").andExpect(jsonPath("$.snapshot.contractualRate").value("0.03"));
        read(path + "/versions/1").andExpect(jsonPath("$.snapshot.contractualRate").value("0.02"));
    }

    @Test
    void aChangeOfTheEventScheduleAloneAlsoMakesANewVersion() throws Exception {
        String path = pathOfTheRegistered(debenture);
        String withoutTheLastCoupon = debenture.replace("null },\n" + " ".repeat(4) + LAST_COUPON, "null }");

        replace(path, "\"1\"", withoutTheLastCoupon)
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ETAG, "\"2\""))
                .andExpect(jsonPath("$.events").value(hasSize(5)))
                .andExpect(jsonPath("$.updatedBy").value("ana"));
        replace(path, "\"2\"", withoutTheLastCoupon.replace("\"0.5\"", "\"0.4\""))
                .andExpect(header().string(HttpHeaders.ETAG, "\"3\""))
                .andExpect(jsonPath("$.events[4].amortizationFraction").value("0.4"));

        read(path + "/versions/3")
                .andExpect(jsonPath("$.snapshot.events").value(hasSize(5)))
                .andExpect(jsonPath("$.snapshot.events[4].amortizationFraction").value("0.4"));
    }

    @Test
    void aChangeWithTheValuesAlreadyStoredKeepsTheVersion() throws Exception {
        String path = pathOfTheRegistered(debenture);

        replace(path, "\"1\"", debenture)
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ETAG, "\"1\""))
                .andExpect(jsonPath("$.updatedBy").value("maria"));

        read(path + "/versions").andExpect(jsonPath("$.items[*].version").value(contains(1)));
    }

    @Test
    void aChangeOfDecimalPlacesAloneMakesANewVersionWithThePlacesThatTheUserTyped() throws Exception {
        String path = pathOfTheRegistered(debenture);

        replace(path, "\"1\"", debenture.replace("\"1000.00\"", "\"1000.0\""))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ETAG, "\"2\""))
                .andExpect(jsonPath("$.faceValueAtIssue").value("1000.0"))
                .andExpect(jsonPath("$.updatedBy").value("ana"));
        replace(path, "\"2\"", debenture.replace("\"1000.00\"", "\"1000.0\"").replace("\"0.5\"", "\"0.50\""))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ETAG, "\"3\""))
                .andExpect(jsonPath("$.events[4].amortizationFraction").value("0.50"));

        read(path)
                .andExpect(jsonPath("$.faceValueAtIssue").value("1000.0"))
                .andExpect(jsonPath("$.events[4].amortizationFraction").value("0.50"));
        read(path + "/versions/1").andExpect(jsonPath("$.snapshot.faceValueAtIssue").value("1000.00"));
        read(path + "/versions/3")
                .andExpect(jsonPath("$.snapshot.faceValueAtIssue").value("1000.0"))
                .andExpect(jsonPath("$.snapshot.events[4].amortizationFraction").value("0.50"));
    }

    @Test
    void aSecurityMovesToAModalityWithALowerInputLimitOnceItsValuesFitIt() throws Exception {
        String withFourPlaces = debenture.replace("\"1000.00\"", "\"1000.0000\"");
        String path = pathOfTheRegistered(withFourPlaces);
        ModalityRules limitOfTwoPlaces = new ModalityRules(Category.HYBRID, IndexFactorApplication.RATE_FACTOR, true,
                DaysOverFixedBase.BUSINESS_252, null, 2, CutRule.ROUND, 8, CutRule.TRUNCATE, 6, true, true, true);
        Modality stricter = modalities.saveAndFlush(new Modality("DEBENTURE-DI-2", "Debenture DI, two places", limitOfTwoPlaces));
        String moved = debenture.replace(debentures.getId().toString(), stricter.getId().toString());

        replace(path, "\"1\"", moved.replace("\"1000.00\"", "\"1000.0000\""))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type").value("/problems/too-many-decimal-places"))
                .andExpect(jsonPath("$.field").value("faceValueAtIssue"));
        replace(path, "\"1\"", moved)
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ETAG, "\"2\""))
                .andExpect(jsonPath("$.modalityId").value(stricter.getId().toString()))
                .andExpect(jsonPath("$.faceValueAtIssue").value("1000.00"));
    }

    @Test
    void aChangeNeedsTheVersionThatTheUserRead() throws Exception {
        String path = pathOfTheRegistered(debenture);
        replace(path, "\"1\"", debenture.replace("\"0.02\"", "\"0.03\""));

        mvc.perform(put(path).with(registrar()).contentType(MediaType.APPLICATION_JSON).content(debenture))
                .andExpect(status().isPreconditionRequired());
        replace(path, "\"1\"", debenture)
                .andExpect(status().isPreconditionFailed())
                .andExpect(jsonPath("$.type").value("/problems/version-conflict"))
                .andExpect(jsonPath("$.readVersion").value(1))
                .andExpect(jsonPath("$.currentVersion").value(2))
                .andExpect(jsonPath("$.updatedBy").value("ana"));
    }

    @Test
    void aChangeToACodeThatAnotherSecurityHoldsIsRefused() throws Exception {
        register(debenture);
        String path = pathOfTheRegistered(coded("DEB-DI-150130"));

        replace(path, "\"1\"", debenture)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/code-taken"));
    }

    @Test
    void aSecurityMovedToAnotherModalityFollowsTheRulesOfThatModality() throws Exception {
        String path = pathOfTheRegistered(debenture);
        Modality ltn = modalities.saveAndFlush(Modalities.ltn());

        replace(path, "\"1\"", debenture.replace(debentures.getId().toString(), ltn.getId().toString()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type").value("/problems/index-not-allowed"))
                .andExpect(jsonPath("$.modalityCode").value("LTN"));
    }

    @Test
    void listsTheSecuritiesInTheOrderOfTheirCodeAndCutsThemIntoPages() throws Exception {
        register(coded("DEB-C"));
        register(coded("DEB-A"));
        register(coded("DEB-B"));

        read(SECURITIES)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].code").value(contains("DEB-A", "DEB-B", "DEB-C")))
                .andExpect(jsonPath("$.items[0].modalityCode").value("DEBENTURE-DI"))
                .andExpect(jsonPath("$.items[0].maturityDate").value("2029-01-15"))
                .andExpect(jsonPath("$.items[0].updatedBy").value("maria"))
                .andExpect(jsonPath("$.nextAfter").value(nullValue()));
        mvc.perform(get(SECURITIES).queryParam("limit", "2").with(reader()))
                .andExpect(jsonPath("$.items[*].code").value(contains("DEB-A", "DEB-B")))
                .andExpect(jsonPath("$.nextAfter").value("DEB-B"));
        mvc.perform(get(SECURITIES).queryParam("limit", "2").queryParam("after", "DEB-B").with(reader()))
                .andExpect(jsonPath("$.items[*].code").value(contains("DEB-C")))
                .andExpect(jsonPath("$.nextAfter").value(nullValue()));
    }

    @Test
    void searchesByCodeAndFiltersByModalityAndByIndex() throws Exception {
        Modality ltn = modalities.saveAndFlush(Modalities.ltn());
        Index selic = indexes.saveAndFlush(new Index("SELIC", "Selic", IndexValueType.DAILY_RATE));
        register(coded("DEB-A"));
        register(coded("DEB-B").replace(di.getId().toString(), selic.getId().toString()));
        register(coded("CRI-A"));

        mvc.perform(get(SECURITIES).queryParam("search", "deb").with(reader()))
                .andExpect(jsonPath("$.items[*].code").value(contains("DEB-A", "DEB-B")));
        mvc.perform(get(SECURITIES).queryParam("indexId", di.getId().toString()).with(reader()))
                .andExpect(jsonPath("$.items[*].code").value(contains("CRI-A", "DEB-A")));
        mvc.perform(get(SECURITIES).queryParam("indexId", di.getId().toString()).queryParam("search", "DEB")
                .queryParam("modalityId", debentures.getId().toString()).with(reader()))
                .andExpect(jsonPath("$.items[*].code").value(contains("DEB-A")));
        mvc.perform(get(SECURITIES).queryParam("modalityId", ltn.getId().toString()).with(reader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").value(empty()))
                .andExpect(jsonPath("$.nextAfter").value(nullValue()));
    }
}
