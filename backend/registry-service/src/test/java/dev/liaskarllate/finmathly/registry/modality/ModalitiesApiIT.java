package dev.liaskarllate.finmathly.registry.modality;

import static dev.liaskarllate.finmathly.registry.access.Callers.reader;
import static dev.liaskarllate.finmathly.registry.access.Callers.registrar;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import dev.liaskarllate.finmathly.registry.TransactionCount;
import dev.liaskarllate.finmathly.registry.index.Index;
import dev.liaskarllate.finmathly.registry.index.IndexRepository;
import dev.liaskarllate.finmathly.registry.index.IndexValueType;
import dev.liaskarllate.finmathly.registry.security.Securities;
import dev.liaskarllate.finmathly.registry.security.Security;
import dev.liaskarllate.finmathly.registry.security.SecurityRepository;
import jakarta.persistence.EntityManagerFactory;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(EmptyTables.class)
class ModalitiesApiIT {

    private static final String MODALITIES = "/registry/modalities";
    private static final String NO_MODALITY = MODALITIES + "/019b2f6e-7c1a-7000-8000-000000000009";

    private static final String NTN_B = """
            {
              "code": "NTN-B",
              "name": "NTN-B",
              "category": "HYBRID",
              "indexFactorApplication": "OUTSTANDING_FACE_VALUE",
              "hasContractualRate": true,
              "contractualRateDayCountConvention": "BUSINESS_SEMIANNUAL",
              "marketRateDayCountConvention": null,
              "inputDecimalPlaces": 8,
              "intermediateCutRule": "TRUNCATE",
              "intermediateDecimalPlaces": 14,
              "outputCutRule": "TRUNCATE",
              "outputDecimalPlaces": 6,
              "allowsInterestPayment": true,
              "allowsAmortization": false,
              "allowsInterestCapitalization": false
            }
            """;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ModalityRepository modalities;

    @Autowired
    private IndexRepository indexes;

    @Autowired
    private SecurityRepository securities;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    private static String withCode(String code) {
        return NTN_B.replace("\"code\": \"NTN-B\"", "\"code\": \"" + code + "\"");
    }

    private static String withName(String name) {
        return NTN_B.replace("\"name\": \"NTN-B\"", "\"name\": \"" + name + "\"");
    }

    private ResultActions register(String body) throws Exception {
        return mvc.perform(post(MODALITIES).with(registrar()).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private String pathOfTheRegistered(String body) throws Exception {
        String id = JsonPath.read(register(body).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(),
                "$.id");
        return MODALITIES + "/" + id;
    }

    private ResultActions replace(String path, String ifMatch, String body) throws Exception {
        return mvc.perform(put(path).with(registrar()).header(HttpHeaders.IF_MATCH, ifMatch)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private String pathOfALockedModality() {
        Modality ntnB = modalities.saveAndFlush(Modalities.ntnB());
        Index ipca = indexes.saveAndFlush(new Index("IPCA", "IPCA", IndexValueType.MONTHLY_INDEX_NUMBER));
        securities.saveAndFlush(new Security(Securities.ntnB2031(ntnB, ipca).build()));
        return MODALITIES + "/" + ntnB.getId();
    }

    @Test
    void aCallReadsWhatItsResponseShowsInOneTransaction() throws Exception {
        TransactionCount transactions = new TransactionCount(entityManagerFactory);

        String path = pathOfTheRegistered(NTN_B);
        assertThat(transactions.sinceTheLastCount()).isEqualTo(1);

        mvc.perform(get(path).with(reader())).andExpect(status().isOk());
        assertThat(transactions.sinceTheLastCount()).isEqualTo(1);

        replace(path, "\"1\"", withName("National Treasury Note, series B")).andExpect(status().isOk());
        assertThat(transactions.sinceTheLastCount()).isEqualTo(1);
    }

    @Test
    void theLengthOfANameCountsUnicodeCharactersSoAnEmojiCountsOnce() throws Exception {
        register(withName("😀".repeat(200))).andExpect(status().isCreated());

        register(withCode("LTN").replace("\"name\": \"NTN-B\"", "\"name\": \"" + "😀".repeat(201) + "\""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registersAModalityAndAnswersWithItsPathItsVersionAndWhoSavedIt() throws Exception {
        ResultActions response = register(NTN_B);
        String id = JsonPath.read(response.andReturn().getResponse().getContentAsString(), "$.id");

        response.andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, MODALITIES + "/" + id))
                .andExpect(header().string(HttpHeaders.ETAG, "\"1\""))
                .andExpect(jsonPath("$.code").value("NTN-B"))
                .andExpect(jsonPath("$.version").value(1))
                .andExpect(jsonPath("$.locked").value(false))
                .andExpect(jsonPath("$.category").value("HYBRID"))
                .andExpect(jsonPath("$.contractualRateDayCountConvention").value("BUSINESS_SEMIANNUAL"))
                .andExpect(jsonPath("$", hasKey("marketRateDayCountConvention")))
                .andExpect(jsonPath("$.marketRateDayCountConvention").value(nullValue()))
                .andExpect(jsonPath("$.intermediateDecimalPlaces").value(14))
                .andExpect(jsonPath("$.allowsInterestPayment").value(true))
                .andExpect(jsonPath("$.createdBy").value("maria"))
                .andExpect(jsonPath("$.updatedBy").value("maria"))
                .andExpect(jsonPath("$.createdAt").value(notNullValue()));
    }

    @Test
    void refusesACodeThatAnotherModalityHoldsAndNamesThatModality() throws Exception {
        String holder = pathOfTheRegistered(NTN_B);

        register(withName("Another NTN-B"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/code-taken"))
                .andExpect(jsonPath("$.code").value("NTN-B"))
                .andExpect(jsonPath("$.modalityId").value(holder.substring(MODALITIES.length() + 1)))
                .andExpect(jsonPath("$.updatedBy").value("maria"))
                .andExpect(jsonPath("$.updatedAt").value(notNullValue()));
    }

    @Test
    void refusesRulesThatContradictEachOtherAndNamesTheField() throws Exception {
        register(NTN_B.replace("\"hasContractualRate\": true", "\"hasContractualRate\": false"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type").value("/problems/modality-rule-inconsistent"))
                .andExpect(jsonPath("$.field").value("hasContractualRate"));
    }

    @Test
    void refusesAMalformedModality() throws Exception {
        register(withCode("ntn-b"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("code"))
                .andExpect(jsonPath("$.errors[0].reason").value("FORMAT"));
        register(NTN_B.replace("\"inputDecimalPlaces\": 8", "\"inputDecimalPlaces\": 1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("inputDecimalPlaces"))
                .andExpect(jsonPath("$.errors[0].reason").value("MINIMUM"));
        register(NTN_B.replace("\"intermediateDecimalPlaces\": 14", "\"intermediateDecimalPlaces\": 35"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("intermediateDecimalPlaces"))
                .andExpect(jsonPath("$.errors[0].reason").value("MAXIMUM"));
        register(NTN_B.replace("\"outputDecimalPlaces\": 6", "\"outputDecimalPlaces\": 35"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("outputDecimalPlaces"))
                .andExpect(jsonPath("$.errors[0].reason").value("MAXIMUM"));
    }

    @Test
    void aChangeThatLeavesTheInputLimitOutIsMalformedAndKeepsTheLimit() throws Exception {
        String path = pathOfTheRegistered(NTN_B);

        replace(path, "\"1\"", NTN_B.replace("\"inputDecimalPlaces\": 8,", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("inputDecimalPlaces"))
                .andExpect(jsonPath("$.errors[0].reason").value("REQUIRED"));
        mvc.perform(get(path).with(reader()))
                .andExpect(jsonPath("$.inputDecimalPlaces").value(8));
    }

    @Test
    void aUserWhoOnlyReadsCannotRegisterAModality() throws Exception {
        mvc.perform(post(MODALITIES).with(reader()).contentType(MediaType.APPLICATION_JSON).content(NTN_B))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.scope").value("registry:write"));
    }

    @Test
    void readsAModalityWithItsVersion() throws Exception {
        mvc.perform(get(pathOfTheRegistered(NTN_B)).with(reader()))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ETAG, "\"1\""))
                .andExpect(jsonPath("$.code").value("NTN-B"))
                .andExpect(jsonPath("$.locked").value(false));
    }

    @Test
    void tellsThatAModalityIsLockedWhileASecurityRefersToIt() throws Exception {
        mvc.perform(get(pathOfALockedModality()).with(reader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.locked").value(true));
    }

    @Test
    void answers404ForAModalityThatDoesNotExist() throws Exception {
        mvc.perform(get(NO_MODALITY).with(reader()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/not-found"));
        mvc.perform(delete(NO_MODALITY).with(registrar())).andExpect(status().isNotFound());
    }

    @Test
    void aChangeToAModalityThatDoesNotExistAnswers404EvenWithACodeThatAnotherHolds() throws Exception {
        pathOfTheRegistered(NTN_B);

        replace(NO_MODALITY, "\"1\"", NTN_B).andExpect(status().isNotFound());
    }

    @Test
    void aChangeIsCheckedAgainstTheStoredModalityBeforeTheRulesThatItCarries() throws Exception {
        String contradictory = NTN_B.replace("\"hasContractualRate\": true", "\"hasContractualRate\": false");

        replace(NO_MODALITY, "\"1\"", contradictory).andExpect(status().isNotFound());
        replace(pathOfALockedModality(), "\"1\"", contradictory).andExpect(status().isConflict());
    }

    @Test
    void aLockedModalityIsRefusedBeforeTheVersionThatTheUserReadIsChecked() throws Exception {
        replace(pathOfALockedModality(), "\"7\"", NTN_B)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/locked"));
    }

    @Test
    void theVersionThatTheUserReadIsCheckedBeforeTheRulesThatAChangeCarries() throws Exception {
        String contradictory = NTN_B.replace("\"hasContractualRate\": true", "\"hasContractualRate\": false");
        String path = pathOfTheRegistered(NTN_B);

        replace(path, "\"7\"", contradictory).andExpect(status().isPreconditionFailed());
        replace(path, "\"1\"", contradictory).andExpect(status().isUnprocessableContent());
    }

    @Test
    void changesAModalityAndRaisesItsVersion() throws Exception {
        String path = pathOfTheRegistered(NTN_B);

        replace(path, "\"1\"", withName("NTN-B Principal"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ETAG, "\"2\""))
                .andExpect(jsonPath("$.name").value("NTN-B Principal"))
                .andExpect(jsonPath("$.version").value(2));
        mvc.perform(get(path).with(reader()))
                .andExpect(header().string(HttpHeaders.ETAG, "\"2\""))
                .andExpect(jsonPath("$.name").value("NTN-B Principal"));
    }

    @Test
    void aChangeWithTheValuesAlreadyStoredKeepsTheVersion() throws Exception {
        String path = pathOfTheRegistered(NTN_B);

        replace(path, "\"1\"", NTN_B)
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ETAG, "\"1\""))
                .andExpect(jsonPath("$.version").value(1));
    }

    @Test
    void refusesAChangeWithoutTheVersionThatTheUserRead() throws Exception {
        mvc.perform(put(pathOfTheRegistered(NTN_B)).with(registrar()).contentType(MediaType.APPLICATION_JSON).content(NTN_B))
                .andExpect(status().isPreconditionRequired())
                .andExpect(jsonPath("$.type").value("/problems/precondition-required"));
    }

    @Test
    void refusesAsMalformedAConditionThatWouldSkipTheCheckOfTheVersion() throws Exception {
        String path = pathOfTheRegistered(NTN_B);

        replace(path, "*", withName("NTN-B Principal"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("If-Match"));
        replace(path, "\"1\", \"2\"", withName("NTN-B Principal")).andExpect(status().isBadRequest());
    }

    @Test
    void refusesAChangeMadeOverAVersionThatIsNoLongerTheCurrentOneAndTellsWhoSavedIt() throws Exception {
        String path = pathOfTheRegistered(NTN_B);
        replace(path, "\"1\"", withName("NTN-B Principal")).andExpect(status().isOk());

        mvc.perform(put(path).with(registrar("pedro")).header(HttpHeaders.IF_MATCH, "\"1\"")
                        .contentType(MediaType.APPLICATION_JSON).content(withName("NTN-B of Pedro")))
                .andExpect(status().isPreconditionFailed())
                .andExpect(jsonPath("$.type").value("/problems/version-conflict"))
                .andExpect(jsonPath("$.readVersion").value(1))
                .andExpect(jsonPath("$.currentVersion").value(2))
                .andExpect(jsonPath("$.updatedBy").value("maria"))
                .andExpect(jsonPath("$.updatedAt").value(notNullValue()));
        mvc.perform(get(path).with(reader())).andExpect(jsonPath("$.name").value("NTN-B Principal"));
    }

    @Test
    void refusesToChangeALockedModality() throws Exception {
        replace(pathOfALockedModality(), "\"1\"", withName("NTN-B Principal"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/locked"))
                .andExpect(jsonPath("$.code").value("NTN-B"));
    }

    @Test
    void refusesToGiveAModalityACodeThatAnotherHolds() throws Exception {
        pathOfTheRegistered(NTN_B);
        String ntnC = pathOfTheRegistered(withCode("NTN-C"));

        replace(ntnC, "\"1\"", NTN_B)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/code-taken"))
                .andExpect(jsonPath("$.code").value("NTN-B"));
    }

    @Test
    void deletesAModality() throws Exception {
        String path = pathOfTheRegistered(NTN_B);

        mvc.perform(delete(path).with(registrar())).andExpect(status().isNoContent());

        mvc.perform(get(path).with(reader())).andExpect(status().isNotFound());
    }

    @Test
    void refusesToDeleteALockedModality() throws Exception {
        mvc.perform(delete(pathOfALockedModality()).with(registrar()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/locked"))
                .andExpect(jsonPath("$.code").value("NTN-B"));
    }

    private void registerFourModalities() throws Exception {
        for (String code : new String[] { "NTN-F", "LTN-X", "NTN-B", "DEBENTURE-DI" }) {
            pathOfTheRegistered(withCode(code));
        }
    }

    @Test
    void listsTheModalitiesInTheOrderOfTheirCodeWithOnlyTheFieldsOfAList() throws Exception {
        registerFourModalities();

        mvc.perform(get(MODALITIES).with(reader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].code").value(contains("DEBENTURE-DI", "LTN-X", "NTN-B", "NTN-F")))
                .andExpect(jsonPath("$.nextAfter").value(nullValue()))
                .andExpect(jsonPath("$.items[0].id").value(notNullValue()))
                .andExpect(jsonPath("$.items[0].name").value("NTN-B"))
                .andExpect(jsonPath("$.items[0].category").value("HYBRID"))
                .andExpect(jsonPath("$.items[0].updatedBy").value("maria"))
                .andExpect(jsonPath("$.items[0].updatedAt").value(notNullValue()))
                .andExpect(jsonPath("$.items[0]", not(hasKey("version"))));
    }

    @Test
    void eachPageStartsAfterTheLastCodeOfThePreviousOne() throws Exception {
        registerFourModalities();

        mvc.perform(get(MODALITIES).with(reader()).param("limit", "2"))
                .andExpect(jsonPath("$.items[*].code").value(contains("DEBENTURE-DI", "LTN-X")))
                .andExpect(jsonPath("$.nextAfter").value("LTN-X"));
        mvc.perform(get(MODALITIES).with(reader()).param("limit", "2").param("after", "LTN-X"))
                .andExpect(jsonPath("$.items[*].code").value(contains("NTN-B", "NTN-F")))
                .andExpect(jsonPath("$.nextAfter").value(nullValue()));
    }

    @Test
    void searchesTheCodesThatStartWithTheTextTypedWithoutRegardToCase() throws Exception {
        registerFourModalities();

        mvc.perform(get(MODALITIES).with(reader()).param("search", "ntn"))
                .andExpect(jsonPath("$.items[*].code").value(contains("NTN-B", "NTN-F")));
        mvc.perform(get(MODALITIES).with(reader()).param("search", "ntn").param("limit", "1"))
                .andExpect(jsonPath("$.items[*].code").value(contains("NTN-B")))
                .andExpect(jsonPath("$.nextAfter").value("NTN-B"));
    }

    @Test
    void aSearchThatFindsNothingAnswersAnEmptyPageAndMatchesWildcardsAsTheyAre() throws Exception {
        registerFourModalities();

        for (String search : new String[] { "CDB", "N_N", "%", "NTN%", "\\" }) {
            mvc.perform(get(MODALITIES).with(reader()).param("search", search))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items").value(empty()))
                    .andExpect(jsonPath("$.nextAfter").value(nullValue()));
        }
    }

    @Test
    void refusesAPageLargerThan50Records() throws Exception {
        mvc.perform(get(MODALITIES).with(reader()).param("limit", "51"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("limit"))
                .andExpect(jsonPath("$.errors[0].reason").value("MAXIMUM"));
    }
}
