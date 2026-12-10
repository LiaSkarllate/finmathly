package dev.liaskarllate.finmathly.registry.index;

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

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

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
import dev.liaskarllate.finmathly.registry.modality.Modalities;
import dev.liaskarllate.finmathly.registry.modality.Modality;
import dev.liaskarllate.finmathly.registry.modality.ModalityRepository;
import dev.liaskarllate.finmathly.registry.security.Securities;
import dev.liaskarllate.finmathly.registry.security.Security;
import dev.liaskarllate.finmathly.registry.security.SecurityRepository;
import jakarta.persistence.EntityManagerFactory;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(EmptyTables.class)
class IndexesApiIT {

    private static final String INDEXES = "/registry/indexes";
    private static final String NO_INDEX = INDEXES + "/019b2f6e-7c1a-7000-8000-000000000009";
    private static final String IPCA = index("IPCA", "IPCA", "MONTHLY_INDEX_NUMBER");

    @Autowired
    private MockMvc mvc;

    @Autowired
    private IndexRepository indexes;

    @Autowired
    private IndexValueRepository indexValues;

    @Autowired
    private ModalityRepository modalities;

    @Autowired
    private SecurityRepository securities;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    private static String index(String code, String name, String valueType) {
        return """
                { "code": "%s", "name": "%s", "valueType": "%s" }
                """.formatted(code, name, valueType);
    }

    private ResultActions register(String body) throws Exception {
        return mvc.perform(post(INDEXES).with(registrar()).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private String pathOfTheRegistered(String body) throws Exception {
        String id = JsonPath.read(register(body).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(),
                "$.id");
        return INDEXES + "/" + id;
    }

    private ResultActions replace(String path, String ifMatch, String body) throws Exception {
        return mvc.perform(put(path).with(registrar()).header(HttpHeaders.IF_MATCH, ifMatch)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private String pathOfAnIndexWithValues() {
        Index ipca = indexes.saveAndFlush(new Index("IPCA", "IPCA", IndexValueType.MONTHLY_INDEX_NUMBER));
        indexValues.saveAndFlush(new IndexValue(ipca, LocalDate.of(2026, 9, 1), new BigDecimal("7421.03"), Clock.systemUTC()));
        indexValues.saveAndFlush(new IndexValue(ipca, LocalDate.of(2026, 10, 1), new BigDecimal("7450.71"), Clock.systemUTC()));
        return INDEXES + "/" + ipca.getId();
    }

    private String pathOfAnIndexOfASecurity() {
        Modality ntnB = modalities.saveAndFlush(Modalities.ntnB());
        Index ipca = indexes.saveAndFlush(new Index("IPCA", "IPCA", IndexValueType.MONTHLY_INDEX_NUMBER));
        securities.saveAndFlush(new Security(Securities.ntnB2031(ntnB, ipca).build()));
        return INDEXES + "/" + ipca.getId();
    }

    @Test
    void registersAnIndexAndAnswersWithItsPathItsVersionAndWhoSavedIt() throws Exception {
        ResultActions response = register(IPCA);
        String id = JsonPath.read(response.andReturn().getResponse().getContentAsString(), "$.id");

        response.andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, INDEXES + "/" + id))
                .andExpect(header().string(HttpHeaders.ETAG, "\"1\""))
                .andExpect(jsonPath("$.code").value("IPCA"))
                .andExpect(jsonPath("$.valueType").value("MONTHLY_INDEX_NUMBER"))
                .andExpect(jsonPath("$.version").value(1))
                .andExpect(jsonPath("$.locked").value(false))
                .andExpect(jsonPath("$", hasKey("latestReferenceDate")))
                .andExpect(jsonPath("$.latestReferenceDate").value(nullValue()))
                .andExpect(jsonPath("$.createdBy").value("maria"))
                .andExpect(jsonPath("$.updatedAt").value(notNullValue()));
    }

    @Test
    void refusesACodeThatAnotherIndexHoldsAndNamesThatIndex() throws Exception {
        String holder = pathOfTheRegistered(IPCA);

        register(index("IPCA", "Another IPCA", "DAILY_RATE"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/code-taken"))
                .andExpect(jsonPath("$.code").value("IPCA"))
                .andExpect(jsonPath("$.indexId").value(holder.substring(INDEXES.length() + 1)))
                .andExpect(jsonPath("$.updatedBy").value("maria"));
    }

    @Test
    void refusesAMalformedIndex() throws Exception {
        register(index("IPCA", "IPCA", "WEEKLY_RATE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("valueType"))
                .andExpect(jsonPath("$.errors[0].reason").value("ENUM"));
        register(index("IPCA", " IPCA", "DAILY_RATE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("name"));
    }

    @Test
    void aUserWhoOnlyReadsCannotRegisterAnIndex() throws Exception {
        mvc.perform(post(INDEXES).with(reader()).contentType(MediaType.APPLICATION_JSON).content(IPCA))
                .andExpect(status().isForbidden());
    }

    @Test
    void aCallReadsWhatItsResponseShowsInOneTransaction() throws Exception {
        TransactionCount transactions = new TransactionCount(entityManagerFactory);

        String path = pathOfTheRegistered(IPCA);
        assertThat(transactions.sinceTheLastCount()).isEqualTo(1);

        mvc.perform(get(path).with(reader())).andExpect(status().isOk());
        assertThat(transactions.sinceTheLastCount()).isEqualTo(1);

        replace(path, "\"1\"", index("IPCA", "Broad consumer price index", "MONTHLY_INDEX_NUMBER")).andExpect(status().isOk());
        assertThat(transactions.sinceTheLastCount()).isEqualTo(1);
    }

    @Test
    void readsAnIndexWithItsVersion() throws Exception {
        mvc.perform(get(pathOfTheRegistered(IPCA)).with(reader()))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ETAG, "\"1\""))
                .andExpect(jsonPath("$.code").value("IPCA"))
                .andExpect(jsonPath("$.locked").value(false));
    }

    @Test
    void anIndexWithValuesIsLockedAndTellsTheReferenceDateOfItsMostRecentValue() throws Exception {
        mvc.perform(get(pathOfAnIndexWithValues()).with(reader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.locked").value(true))
                .andExpect(jsonPath("$.latestReferenceDate").value("2026-10-01"));
    }

    @Test
    void anIndexOfASecurityIsLockedEvenWithoutValues() throws Exception {
        mvc.perform(get(pathOfAnIndexOfASecurity()).with(reader()))
                .andExpect(jsonPath("$.locked").value(true))
                .andExpect(jsonPath("$.latestReferenceDate").value(nullValue()));
    }

    @Test
    void answers404ForAnIndexThatDoesNotExist() throws Exception {
        pathOfTheRegistered(IPCA);

        mvc.perform(get(NO_INDEX).with(reader()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/not-found"));
        replace(NO_INDEX, "\"1\"", IPCA).andExpect(status().isNotFound());
        mvc.perform(delete(NO_INDEX).with(registrar())).andExpect(status().isNotFound());
    }

    @Test
    void changesAnIndexAndRaisesItsVersion() throws Exception {
        String path = pathOfTheRegistered(IPCA);

        replace(path, "\"1\"", index("IPCA", "Broad consumer price index", "MONTHLY_INDEX_NUMBER"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ETAG, "\"2\""))
                .andExpect(jsonPath("$.name").value("Broad consumer price index"))
                .andExpect(jsonPath("$.version").value(2));
    }

    @Test
    void aChangeWithTheValuesAlreadyStoredKeepsTheVersion() throws Exception {
        replace(pathOfTheRegistered(IPCA), "\"1\"", IPCA)
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ETAG, "\"1\""));
    }

    @Test
    void refusesAChangeWithoutTheVersionThatTheUserReadOrWithOneThatSkipsTheCheck() throws Exception {
        String path = pathOfTheRegistered(IPCA);

        mvc.perform(put(path).with(registrar()).contentType(MediaType.APPLICATION_JSON).content(IPCA))
                .andExpect(status().isPreconditionRequired());
        replace(path, "*", IPCA).andExpect(status().isBadRequest());
    }

    @Test
    void refusesAChangeMadeOverAVersionThatIsNoLongerTheCurrentOne() throws Exception {
        String path = pathOfTheRegistered(IPCA);
        replace(path, "\"1\"", index("IPCA", "Broad consumer price index", "MONTHLY_INDEX_NUMBER")).andExpect(status().isOk());

        replace(path, "\"1\"", index("IPCA", "Consumer prices", "MONTHLY_INDEX_NUMBER"))
                .andExpect(status().isPreconditionFailed())
                .andExpect(jsonPath("$.type").value("/problems/version-conflict"))
                .andExpect(jsonPath("$.readVersion").value(1))
                .andExpect(jsonPath("$.currentVersion").value(2))
                .andExpect(jsonPath("$.updatedBy").value("maria"));
    }

    @Test
    void refusesToChangeOrDeleteALockedIndex() throws Exception {
        String path = pathOfAnIndexWithValues();

        replace(path, "\"1\"", index("IPCA", "IPCA", "DAILY_RATE"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/locked"))
                .andExpect(jsonPath("$.code").value("IPCA"));
        mvc.perform(delete(path).with(registrar()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/locked"));
    }

    @Test
    void aLockedIndexIsRefusedBeforeTheVersionThatTheUserReadIsChecked() throws Exception {
        replace(pathOfAnIndexWithValues(), "\"7\"", index("IPCA", "IPCA", "DAILY_RATE"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/locked"));
    }

    @Test
    void refusesToGiveAnIndexACodeThatAnotherHolds() throws Exception {
        pathOfTheRegistered(IPCA);
        String igpM = pathOfTheRegistered(index("IGP-M", "IGP-M", "MONTHLY_INDEX_NUMBER"));

        replace(igpM, "\"1\"", index("IPCA", "IGP-M", "MONTHLY_INDEX_NUMBER"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/code-taken"));
    }

    @Test
    void deletesAnIndex() throws Exception {
        String path = pathOfTheRegistered(IPCA);

        mvc.perform(delete(path).with(registrar())).andExpect(status().isNoContent());

        mvc.perform(get(path).with(reader())).andExpect(status().isNotFound());
    }

    @Test
    void listsTheIndexesInTheOrderOfTheirCodeWithTheReferenceDateOfTheirMostRecentValue() throws Exception {
        pathOfAnIndexWithValues();
        pathOfTheRegistered(index("IGP-M", "IGP-M", "MONTHLY_INDEX_NUMBER"));
        pathOfTheRegistered(index("DI", "DI", "DAILY_RATE"));

        mvc.perform(get(INDEXES).with(reader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].code").value(contains("DI", "IGP-M", "IPCA")))
                .andExpect(jsonPath("$.nextAfter").value(nullValue()))
                .andExpect(jsonPath("$.items[0].valueType").value("DAILY_RATE"))
                .andExpect(jsonPath("$.items[0].latestReferenceDate").value(nullValue()))
                .andExpect(jsonPath("$.items[0]", hasKey("latestReferenceDate")))
                .andExpect(jsonPath("$.items[2].latestReferenceDate").value("2026-10-01"))
                .andExpect(jsonPath("$.items[2].updatedBy").value(notNullValue()))
                .andExpect(jsonPath("$.items[2]", not(hasKey("version"))));
    }

    @Test
    void pagesAndSearchesTheIndexesByCode() throws Exception {
        for (String code : new String[] { "IPCA", "IGP-M", "DI", "IGP-DI" }) {
            pathOfTheRegistered(index(code, code, "MONTHLY_INDEX_NUMBER"));
        }

        mvc.perform(get(INDEXES).with(reader()).param("limit", "2"))
                .andExpect(jsonPath("$.items[*].code").value(contains("DI", "IGP-DI")))
                .andExpect(jsonPath("$.nextAfter").value("IGP-DI"));
        mvc.perform(get(INDEXES).with(reader()).param("limit", "2").param("after", "IGP-DI"))
                .andExpect(jsonPath("$.items[*].code").value(contains("IGP-M", "IPCA")))
                .andExpect(jsonPath("$.nextAfter").value(nullValue()));
        mvc.perform(get(INDEXES).with(reader()).param("search", "igp"))
                .andExpect(jsonPath("$.items[*].code").value(contains("IGP-DI", "IGP-M")));
        mvc.perform(get(INDEXES).with(reader()).param("search", "I_P"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").value(empty()));
    }
}
