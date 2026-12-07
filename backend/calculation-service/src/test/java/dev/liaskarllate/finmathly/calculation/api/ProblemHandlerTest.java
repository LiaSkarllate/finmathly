package dev.liaskarllate.finmathly.calculation.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.lang.Nullable;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import dev.liaskarllate.finmathly.calculation.rejection.NotCalculableException;
import dev.liaskarllate.finmathly.calculation.security.SecurityNotFoundException;

@WebMvcTest(ProblemHandlerTest.Probe.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(ProblemHandlerTest.Probe.class)
class ProblemHandlerTest {

    private static final String SECURITY_ID = "0192f4a1-7c3e-7b2a-9d41-5e8f2c6a1b03";
    private static final String PRICES = "/calculation/probes/" + SECURITY_ID + "/prices";

    @TestComponent
    @RestController
    static class Probe {

        record Echo(LocalDate calculationDate, @Nullable BigDecimal marketRate) {
        }

        @GetMapping("/calculation/probes/{securityId}/prices")
        Echo read(@PathVariable("securityId") UUID securityId, @RequestParam("calculationDate") LocalDate calculationDate,
                @RequestParam(value = "marketRate", required = false) @Nullable BigDecimal marketRate) {
            return new Echo(calculationDate, marketRate);
        }

        @GetMapping("/calculation/probes/not-calculable")
        void rejectACalculation() {
            Map<String, Object> fields = new HashMap<>();
            fields.put("securityCode", "NTN-B-150531");
            fields.put("calculationDate", LocalDate.of(2026, 6, 15));
            fields.put("indexCode", "IPCA");
            fields.put("missingReferenceDate", LocalDate.of(2026, 5, 1));
            fields.put("date", LocalDate.of(2026, 6, 15));
            fields.put("latestReferenceDate", LocalDate.of(2026, 4, 1));
            fields.put("latestUsableDate", null);
            throw new NotCalculableException("index-value-missing",
                    "The index IPCA has no value with the reference date 2026-05-01. Please register it.", fields);
        }

        @GetMapping("/calculation/probes/missing-security")
        void readASecurityThatNeverArrived() {
            throw new SecurityNotFoundException(UUID.fromString(SECURITY_ID));
        }

        @GetMapping("/calculation/probes/defect")
        void fail() {
            throw new IllegalStateException("The table security_snapshot is out of reach.");
        }
    }

    @Autowired
    private MockMvc mvc;

    private ResultActions read(String path) throws Exception {
        return mvc.perform(get(path));
    }

    private static void assertInvalid(ResultActions response, String field, String reason) throws Exception {
        response.andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/invalid-request"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value(field))
                .andExpect(jsonPath("$.errors[0].reason").value(reason));
    }

    @Test
    void aRejectedCalculationIs422WithTheTypeOfItsReasonAndEachValueInAFieldOfItsOwn() throws Exception {
        read("/calculation/probes/not-calculable")
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/index-value-missing"))
                .andExpect(jsonPath("$.title").value("Index value missing"))
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.detail", containsString("Please register it.")))
                .andExpect(jsonPath("$.securityCode").value("NTN-B-150531"))
                .andExpect(jsonPath("$.calculationDate").value("2026-06-15"))
                .andExpect(jsonPath("$.missingReferenceDate").value("2026-05-01"))
                .andExpect(jsonPath("$.latestReferenceDate").value("2026-04-01"));
    }

    @Test
    void aFieldWithoutAValueStillTravelsAsNull() throws Exception {
        read("/calculation/probes/not-calculable")
                .andExpect(jsonPath("$", hasKey("latestUsableDate")))
                .andExpect(jsonPath("$.latestUsableDate", nullValue()));
    }

    @Test
    void aSecurityWhoseSnapshotNeverArrivedIs404() throws Exception {
        read("/calculation/probes/missing-security")
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/not-found"))
                .andExpect(jsonPath("$.detail", containsString(SECURITY_ID)));
    }

    @Test
    void aPathThatNoResourceHasIs404() throws Exception {
        read("/calculation/nothing")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/not-found"));
    }

    @Test
    void aDefectIs500AndSaysNothingOfItsCause() throws Exception {
        read("/calculation/probes/defect")
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/internal-error"))
                .andExpect(jsonPath("$.detail", not(containsString("security_snapshot"))));
    }

    @Test
    void aRequestWithoutARequiredParameterIs400() throws Exception {
        assertInvalid(read(PRICES), "calculationDate", "REQUIRED");
    }

    @Test
    void aDateInAnotherFormatIs400() throws Exception {
        assertInvalid(read(PRICES + "?calculationDate=30/11/2026"), "calculationDate", "FORMAT");
    }

    @Test
    void aDecimalWrittenWithACommaIs400() throws Exception {
        assertInvalid(read(PRICES + "?calculationDate=2026-11-30&marketRate=0,1425"), "marketRate", "FORMAT");
    }

    @Test
    void anIdThatIsNotAUuidIs400() throws Exception {
        assertInvalid(read("/calculation/probes/NTN-B/prices?calculationDate=2026-11-30"), "securityId", "FORMAT");
    }

    @Test
    void aDecimalIsReadFromTheQueryStringAndWrittenAsAJsonStringWithItsPlaces() throws Exception {
        read(PRICES + "?calculationDate=2026-11-30&marketRate=0.142500")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calculationDate").value("2026-11-30"))
                .andExpect(jsonPath("$.marketRate").value("0.142500"));
    }

    @Test
    void aRequestWithoutAnOptionalParameterIsAccepted() throws Exception {
        read(PRICES + "?calculationDate=2026-11-30")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marketRate", nullValue()));
    }
}
