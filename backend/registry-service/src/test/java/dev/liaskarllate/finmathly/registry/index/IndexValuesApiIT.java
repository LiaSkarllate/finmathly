package dev.liaskarllate.finmathly.registry.index;

import static dev.liaskarllate.finmathly.registry.access.Callers.reader;
import static dev.liaskarllate.finmathly.registry.access.Callers.registrar;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import dev.liaskarllate.finmathly.registry.EmptyTables;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(EmptyTables.class)
class IndexValuesApiIT {

    private static final String NO_INDEX = "/registry/indexes/019b2f6e-7c1a-7000-8000-000000000009/values";
    private static final String APRIL = "2026-04-01";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private IndexRepository indexes;

    @Autowired
    private IndexValueRepository indexValues;

    @Autowired
    private IndexValueHistoryRepository history;

    @Autowired
    private JsonMapper json;

    private Index ipca;
    private String values;

    @BeforeEach
    void registerTheIndex() {
        ipca = indexes.saveAndFlush(new Index("IPCA", "IPCA", IndexValueType.MONTHLY_INDEX_NUMBER));
        values = "/registry/indexes/" + ipca.getId() + "/values";
    }

    private static MockHttpServletRequestBuilder valueOf(String path, String value) {
        return put(path).with(registrar()).contentType(MediaType.APPLICATION_JSON).content("""
                { "value": "%s" }
                """.formatted(value));
    }

    private ResultActions add(String referenceDate, String value) throws Exception {
        return mvc.perform(valueOf(values + "/" + referenceDate, value).header(HttpHeaders.IF_NONE_MATCH, "*"));
    }

    private ResultActions correct(String referenceDate, String ifMatch, String value) throws Exception {
        return mvc.perform(valueOf(values + "/" + referenceDate, value).header(HttpHeaders.IF_MATCH, ifMatch));
    }

    private void store(Index index, String... referenceDates) {
        for (String referenceDate : referenceDates) {
            indexValues.saveAndFlush(new IndexValue(index, LocalDate.parse(referenceDate), new BigDecimal("7500.00"), Clock.systemUTC()));
        }
    }

    private List<IndexValueHistory> versionsOfApril() {
        return history.findByIndexValueOrderByVersionDesc(
                indexValues.findByIndexAndReferenceDate(ipca, LocalDate.parse(APRIL)).orElseThrow());
    }

    @Test
    void addsAValueAndAnswersWithItsPathItsVersionAndWhoSavedIt() throws Exception {
        add(APRIL, "7596.09")
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, values + "/" + APRIL))
                .andExpect(header().string(HttpHeaders.ETAG, "\"1\""))
                .andExpect(jsonPath("$.referenceDate").value(APRIL))
                .andExpect(jsonPath("$.value").value("7596.09"))
                .andExpect(jsonPath("$.version").value(1))
                .andExpect(jsonPath("$.createdBy").value("maria"))
                .andExpect(jsonPath("$.createdAt").value(notNullValue()))
                .andExpect(jsonPath("$.updatedBy").value("maria"))
                .andExpect(jsonPath("$.updatedAt").value(notNullValue()));
    }

    @Test
    void aValueAddedEntersItsHistoryWithItsIndexValueSnapshot() throws Exception {
        add(APRIL, "7596.09");

        List<IndexValueHistory> versions = versionsOfApril();

        assertThat(versions).hasSize(1);
        assertThat(versions.getFirst().getVersion()).isEqualTo(1);
        assertThat(versions.getFirst().getPublishedAt()).isNull();
        assertThat(json.readTree(versions.getFirst().getSnapshot())).isEqualTo(json.readTree("""
                {
                  "indexId": "%s",
                  "indexCode": "IPCA",
                  "referenceDate": "2026-04-01",
                  "valueType": "MONTHLY_INDEX_NUMBER",
                  "value": "7596.09",
                  "version": 1
                }
                """.formatted(ipca.getId())));
    }

    @Test
    void aValueLocksItsIndexAndBecomesItsLatestReferenceDate() throws Exception {
        add(APRIL, "7596.09");

        mvc.perform(get("/registry/indexes/" + ipca.getId()).with(reader()))
                .andExpect(jsonPath("$.locked").value(true))
                .andExpect(jsonPath("$.latestReferenceDate").value(APRIL));
    }

    @Test
    void aValueAddedAgainFindsTheFirstOneAndNamesNoVersionRead() throws Exception {
        add(APRIL, "7596.09");

        add(APRIL, "7596.09")
                .andExpect(status().isPreconditionFailed())
                .andExpect(jsonPath("$.type").value("/problems/version-conflict"))
                .andExpect(jsonPath("$.readVersion").value(nullValue()))
                .andExpect(jsonPath("$.currentVersion").value(1))
                .andExpect(jsonPath("$.updatedBy").value("maria"))
                .andExpect(jsonPath("$.updatedAt").value(notNullValue()));
    }

    @Test
    void correctsAValueOverTheVersionReadAndKeepsBothVersionsInItsHistory() throws Exception {
        add(APRIL, "7596.09");

        correct(APRIL, "\"1\"", "7596.10")
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ETAG, "\"2\""))
                .andExpect(header().doesNotExist(HttpHeaders.LOCATION))
                .andExpect(jsonPath("$.value").value("7596.10"))
                .andExpect(jsonPath("$.version").value(2));

        mvc.perform(get(values + "/" + APRIL + "/versions").with(reader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].version").value(contains(2, 1)))
                .andExpect(jsonPath("$.items[*].value").value(contains("7596.10", "7596.09")))
                .andExpect(jsonPath("$.items[0].createdBy").value("maria"))
                .andExpect(jsonPath("$.items[0].createdAt").value(notNullValue()))
                .andExpect(jsonPath("$.items[0].publishedAt").value(nullValue()));
    }

    @Test
    void aCorrectionWithTheValueAlreadyStoredKeepsTheVersionAndTheHistory() throws Exception {
        add(APRIL, "7596.09");

        correct(APRIL, "\"1\"", "7596.09")
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ETAG, "\"1\""))
                .andExpect(jsonPath("$.value").value("7596.09"));

        assertThat(versionsOfApril()).hasSize(1);
    }

    @Test
    void aCorrectionOfTheDecimalPlacesAloneMakesANewVersion() throws Exception {
        add(APRIL, "7596.09");

        correct(APRIL, "\"1\"", "7596.090")
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ETAG, "\"2\""))
                .andExpect(jsonPath("$.value").value("7596.090"));

        mvc.perform(get(values + "/" + APRIL + "/versions").with(reader()))
                .andExpect(jsonPath("$.items[*].value").value(contains("7596.090", "7596.09")));
        mvc.perform(get(values).queryParam("referenceDate", APRIL).with(reader()))
                .andExpect(jsonPath("$.items[0].value").value("7596.090"));
    }

    @Test
    void aCorrectionOverAnOldVersionSaysWhoSavedTheCurrentOne() throws Exception {
        add(APRIL, "7596.09");
        mvc.perform(valueOf(values + "/" + APRIL, "7596.10").with(registrar("ana")).header(HttpHeaders.IF_MATCH, "\"1\""));

        correct(APRIL, "\"1\"", "7596.11")
                .andExpect(status().isPreconditionFailed())
                .andExpect(jsonPath("$.type").value("/problems/version-conflict"))
                .andExpect(jsonPath("$.readVersion").value(1))
                .andExpect(jsonPath("$.currentVersion").value(2))
                .andExpect(jsonPath("$.updatedBy").value("ana"));
    }

    @Test
    void aCorrectionOfADateWithoutAValueFindsNoCurrentVersion() throws Exception {
        correct(APRIL, "\"1\"", "7596.09")
                .andExpect(status().isPreconditionFailed())
                .andExpect(jsonPath("$.readVersion").value(1))
                .andExpect(jsonPath("$.currentVersion").value(nullValue()))
                .andExpect(jsonPath("$.updatedBy").value(nullValue()))
                .andExpect(jsonPath("$.updatedAt").value(nullValue()));
    }

    @Test
    void aCallWithoutACondition() throws Exception {
        mvc.perform(valueOf(values + "/" + APRIL, "7596.09"))
                .andExpect(status().isPreconditionRequired())
                .andExpect(jsonPath("$.type").value("/problems/precondition-required"));
    }

    @Test
    void aCallWithBothConditionsNeverPasses() throws Exception {
        add(APRIL, "7596.09");

        mvc.perform(valueOf(values + "/" + APRIL, "7596.10").header(HttpHeaders.IF_MATCH, "\"1\"").header(HttpHeaders.IF_NONE_MATCH, "*"))
                .andExpect(status().isPreconditionFailed());
        mvc.perform(get(values + "/" + APRIL).with(reader())).andExpect(jsonPath("$.value").value("7596.09"));
    }

    @Test
    void aMalformedConditionIsAMalformedRequest() throws Exception {
        mvc.perform(valueOf(values + "/" + APRIL, "7596.09").header(HttpHeaders.IF_NONE_MATCH, "\"1\""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("If-None-Match"));
        correct(APRIL, "*", "7596.09")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("If-Match"));
    }

    @Test
    void aMalformedValueOrReferenceDateIsAMalformedRequest() throws Exception {
        mvc.perform(put(values + "/" + APRIL).with(registrar()).header(HttpHeaders.IF_NONE_MATCH, "*")
                .contentType(MediaType.APPLICATION_JSON).content("{ \"value\": 7596.09 }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("value"));
        add("2026-13-01", "7596.09")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("referenceDate"));
    }

    @Test
    void aValueFollowsTheRulesOfTheValueTypeOfItsIndex() throws Exception {
        add("2026-04-02", "7596.09")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type").value("/problems/reference-date-not-first-of-month"));
        add(APRIL, "0")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type").value("/problems/index-value-out-of-range"));

        add(APRIL, "7596.09");
        correct(APRIL, "\"1\"", "-1")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type").value("/problems/index-value-out-of-range"));
    }

    @Test
    void aUserWhoOnlyReadsCannotAddAValue() throws Exception {
        mvc.perform(valueOf(values + "/" + APRIL, "7596.09").with(reader()).header(HttpHeaders.IF_NONE_MATCH, "*"))
                .andExpect(status().isForbidden());
    }

    @Test
    void readsAValueWithItsVersion() throws Exception {
        add(APRIL, "7596.09");

        mvc.perform(get(values + "/" + APRIL).with(reader()))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ETAG, "\"1\""))
                .andExpect(jsonPath("$.referenceDate").value(APRIL))
                .andExpect(jsonPath("$.value").value("7596.09"))
                .andExpect(jsonPath("$.updatedBy").value("maria"));
    }

    @Test
    void aDateWithoutAValueAnswers404() throws Exception {
        mvc.perform(get(values + "/" + APRIL).with(reader()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/not-found"));
        mvc.perform(get(values + "/" + APRIL + "/versions").with(reader())).andExpect(status().isNotFound());
    }

    @Test
    void anIndexThatDoesNotExistAnswers404() throws Exception {
        mvc.perform(get(NO_INDEX).with(reader())).andExpect(status().isNotFound());
        mvc.perform(get(NO_INDEX + "/" + APRIL).with(reader())).andExpect(status().isNotFound());
        mvc.perform(get(NO_INDEX + "/" + APRIL + "/versions").with(reader())).andExpect(status().isNotFound());
        mvc.perform(valueOf(NO_INDEX + "/" + APRIL, "7596.09").header(HttpHeaders.IF_NONE_MATCH, "*"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/not-found"));
    }

    @Test
    void listsTheValuesOfAnIndexFromTheMostRecentReferenceDateBackwards() throws Exception {
        Index igpM = indexes.saveAndFlush(new Index("IGP-M", "IGP-M", IndexValueType.MONTHLY_INDEX_NUMBER));
        store(ipca, "2026-02-01", APRIL, "2026-03-01");
        store(igpM, "2026-05-01");

        mvc.perform(get(values).with(reader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].referenceDate").value(contains(APRIL, "2026-03-01", "2026-02-01")))
                .andExpect(jsonPath("$.items[0].value").value("7500.00"))
                .andExpect(jsonPath("$.items[0].version").value(1))
                .andExpect(jsonPath("$.items[0].updatedAt").value(notNullValue()))
                .andExpect(jsonPath("$.nextBefore").value(nullValue()));
    }

    @Test
    void cutsTheValuesIntoPagesByReferenceDate() throws Exception {
        store(ipca, "2026-01-01", "2026-02-01", "2026-03-01", APRIL);

        mvc.perform(get(values).queryParam("limit", "2").with(reader()))
                .andExpect(jsonPath("$.items[*].referenceDate").value(contains(APRIL, "2026-03-01")))
                .andExpect(jsonPath("$.nextBefore").value("2026-03-01"));
        mvc.perform(get(values).queryParam("limit", "2").queryParam("before", "2026-03-01").with(reader()))
                .andExpect(jsonPath("$.items[*].referenceDate").value(contains("2026-02-01", "2026-01-01")))
                .andExpect(jsonPath("$.nextBefore").value(nullValue()));
    }

    @Test
    void searchesTheValueOfOneReferenceDate() throws Exception {
        store(ipca, "2026-02-01", "2026-03-01", APRIL);

        mvc.perform(get(values).queryParam("referenceDate", "2026-03-01").with(reader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].referenceDate").value(contains("2026-03-01")))
                .andExpect(jsonPath("$.nextBefore").value(nullValue()));
        mvc.perform(get(values).queryParam("referenceDate", "2025-03-01").with(reader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").value(empty()))
                .andExpect(jsonPath("$.nextBefore").value(nullValue()));
    }
}
