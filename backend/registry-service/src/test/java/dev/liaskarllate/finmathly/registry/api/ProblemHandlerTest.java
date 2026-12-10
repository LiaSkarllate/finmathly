package dev.liaskarllate.finmathly.registry.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import dev.liaskarllate.finmathly.registry.api.model.IndexValueTypeDto;
import dev.liaskarllate.finmathly.registry.api.model.SecurityInputDto;
import dev.liaskarllate.finmathly.registry.rule.BrokenRuleException;
import dev.liaskarllate.finmathly.registry.rule.ConflictException;
import dev.liaskarllate.finmathly.registry.version.VersionConflictException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

@WebMvcTest(ProblemHandlerTest.Probe.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(ProblemHandlerTest.Probe.class)
class ProblemHandlerTest {

    private static final String PROBE = "/registry/probes/019b2f6e-7c1a-7000-8000-000000000001";

    private static final String NTN_B_2031 = """
            {
              "code": "NTN-B-150531",
              "name": "NTN-B May 2031",
              "modalityId": "019b2f6e-7c1a-7000-8000-000000000002",
              "faceValueAtIssue": "1000.00",
              "issueDate": "2026-01-14",
              "compoundingStartDate": "2025-11-15",
              "adjustmentStartDate": "2000-07-15",
              "maturityDate": "2031-05-15",
              "contractualRate": "0.06",
              "indexId": "019b2f6e-7c1a-7000-8000-000000000003",
              "indexPercentage": "1.00",
              "amortizationBase": null,
              "events": [
                { "eventDate": "2026-05-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null },
                { "eventDate": "2026-11-15", "eventType": "INTEREST_PAYMENT", "amortizationFraction": null }
              ]
            }
            """;

    @TestComponent
    @RestController
    static class Probe {

        @PutMapping(PROBE_PATH)
        void replace(@PathVariable("probeId") UUID probeId, @Valid @RequestBody SecurityInputDto body,
                @Min(1) @Max(50) @RequestParam(value = "limit", required = false) Integer limit,
                @Pattern(regexp = "^\"[1-9][0-9]*\"$") @RequestHeader(value = "If-Match", required = false) String ifMatch) {
        }

        @GetMapping(PROBE_PATH)
        void read(@PathVariable("probeId") UUID probeId, @RequestParam("calculationDate") LocalDate calculationDate,
                @RequestParam(value = "valueType", required = false) IndexValueTypeDto valueType) {
        }

        @GetMapping("/registry/probes/answer")
        Map<String, String> answer() {
            return Map.of("code", "NTN-B");
        }

        @GetMapping("/registry/probes/broken-rule")
        void breakARule() {
            throw new BrokenRuleException("event-out-of-term",
                    "The event on 2031-05-15 is not before the maturity date. Please move or remove it.",
                    Map.of("eventDate", LocalDate.of(2031, 5, 15)));
        }

        @GetMapping("/registry/probes/code-taken")
        void takeACodeTwice() {
            throw new ConflictException("code-taken", "The code NTN-B is already taken. Please choose another code.",
                    Map.of("code", "NTN-B", "modalityId", UUID.fromString("019b2f6e-7c1a-7000-8000-000000000002"),
                            "updatedBy", "maria", "updatedAt", SAVED_AT));
        }

        @GetMapping("/registry/probes/stale-version")
        void changeOverAStaleVersion() {
            throw new VersionConflictException(BigInteger.valueOf(3), 4, "maria", SAVED_AT);
        }

        @GetMapping("/registry/probes/missing-value")
        void changeAValueThatDoesNotExist() {
            throw new VersionConflictException(BigInteger.valueOf(3), null, null, null);
        }

        @PutMapping("/registry/probes/condition")
        void changeUnderACondition(@RequestHeader(value = "If-Match", required = false) String ifMatch) {
            EntityTag.readVersionOf(ifMatch);
        }

        @GetMapping("/registry/probes/missing-record")
        void readAMissingRecord() {
            throw new RecordNotFoundException("modality", UUID.fromString("019b2f6e-7c1a-7000-8000-000000000002"));
        }

        @GetMapping("/registry/probes/defect")
        void fail() {
            throw new IllegalStateException("the password of the database is hunter2");
        }

        private static final String PROBE_PATH = "/registry/probes/{probeId}";
        private static final Instant SAVED_AT = Instant.parse("2026-03-02T14:30:00Z");
    }

    @Autowired
    private MockMvc mvc;

    private ResultActions replaceWith(String body) throws Exception {
        return send(put(PROBE).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions send(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request);
    }

    private static void assertInvalid(ResultActions response, String field, String reason) throws Exception {
        response.andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/invalid-request"))
                .andExpect(jsonPath("$.title").value("Invalid request"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value(field))
                .andExpect(jsonPath("$.errors[0].reason").value(reason));
    }

    @Test
    void acceptsARequestThatFollowsTheContract() throws Exception {
        send(put(PROBE).contentType(MediaType.APPLICATION_JSON).content(NTN_B_2031).param("limit", "50")
                .header("If-Match", "\"3\"")).andExpect(status().isOk());
    }

    @Test
    void aMissingFieldIsRequired() throws Exception {
        assertInvalid(replaceWith(NTN_B_2031.replace("\"code\": \"NTN-B-150531\",", "")), "code", "REQUIRED");
    }

    @Test
    void aCodeInLowercaseBreaksItsFormat() throws Exception {
        assertInvalid(replaceWith(NTN_B_2031.replace("NTN-B-150531", "ntn-b-150531")), "code", "FORMAT");
    }

    @Test
    void aNameOfMoreThan200CharactersBreaksItsLength() throws Exception {
        assertInvalid(replaceWith(NTN_B_2031.replace("NTN-B May 2031", "n".repeat(201))), "name", "LENGTH");
    }

    @Test
    void aDecimalWrittenAsAJsonNumberHasTheWrongType() throws Exception {
        assertInvalid(replaceWith(NTN_B_2031.replace("\"1000.00\"", "1000.00")), "faceValueAtIssue", "TYPE");
    }

    @Test
    void aDecimalWrittenWithACommaBreaksItsFormat() throws Exception {
        assertInvalid(replaceWith(NTN_B_2031.replace("\"0.06\"", "\"0,06\"")), "contractualRate", "FORMAT");
    }

    @Test
    void aDateInAnotherFormatBreaksItsFormat() throws Exception {
        assertInvalid(replaceWith(NTN_B_2031.replace("2026-01-14", "14/01/2026")), "issueDate", "FORMAT");
    }

    @Test
    void anIdThatIsNotAUuidBreaksItsFormat() throws Exception {
        assertInvalid(replaceWith(NTN_B_2031.replace("019b2f6e-7c1a-7000-8000-000000000002", "NTN-B")), "modalityId", "FORMAT");
        assertInvalid(send(put("/registry/probes/NTN-B").contentType(MediaType.APPLICATION_JSON).content(NTN_B_2031)),
                "probeId", "FORMAT");
    }

    @Test
    void aValueOutsideAnEnumerationIsNamedByItsPathInTheBody() throws Exception {
        assertInvalid(replaceWith(NTN_B_2031.replace("\"2026-11-15\", \"eventType\": \"INTEREST_PAYMENT\"",
                "\"2026-11-15\", \"eventType\": \"COUPON\"")), "events[1].eventType", "ENUM");
        assertInvalid(send(get(PROBE).param("calculationDate", "2026-01-14").param("valueType", "WEEKLY")), "valueType", "ENUM");
    }

    @Test
    void aMissingFieldInsideTheEventsIsNamedByItsPathInTheBody() throws Exception {
        assertInvalid(replaceWith(NTN_B_2031.replace("\"eventDate\": \"2026-11-15\", ", "")), "events[1].eventDate", "REQUIRED");
    }

    @Test
    void aRequiredFieldThatMayBeNullMustStillBeInTheBody() throws Exception {
        assertInvalid(replaceWith(NTN_B_2031.replace("\"amortizationBase\": null,", "")), "amortizationBase", "REQUIRED");
        assertInvalid(replaceWith(NTN_B_2031.replace("\"INTEREST_PAYMENT\", \"amortizationFraction\": null },",
                "\"INTEREST_PAYMENT\" },")), "events[0].amortizationFraction", "REQUIRED");
    }

    @Test
    void aNullAmongTheEventsIsRequiredToBeAnEvent() throws Exception {
        assertInvalid(replaceWith(NTN_B_2031.replace(
                "{ \"eventDate\": \"2026-11-15\", \"eventType\": \"INTEREST_PAYMENT\", \"amortizationFraction\": null }", "null")),
                "events[1]", "REQUIRED");
    }

    /** README 3.8.2: the framework answers these three, with the status as the only name of the error. */
    @Test
    void aCallOutsideTheContractGetsAStatusOfTheFrameworkAndNoTypeOfItsOwn() throws Exception {
        send(delete(PROBE))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").doesNotExist());
        send(get("/registry/probes/answer").accept(MediaType.TEXT_PLAIN))
                .andExpect(status().isNotAcceptable())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").doesNotExist());
        send(put(PROBE).contentType(MediaType.TEXT_PLAIN).content("NTN-B"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").doesNotExist());
    }

    @Test
    void aParameterOutsideItsLimitsBreaksItsMinimumOrItsMaximum() throws Exception {
        assertInvalid(send(put(PROBE).contentType(MediaType.APPLICATION_JSON).content(NTN_B_2031).param("limit", "0")),
                "limit", "MINIMUM");
        assertInvalid(send(put(PROBE).contentType(MediaType.APPLICATION_JSON).content(NTN_B_2031).param("limit", "51")),
                "limit", "MAXIMUM");
    }

    @Test
    void aParameterThatIsNotANumberHasTheWrongType() throws Exception {
        assertInvalid(send(put(PROBE).contentType(MediaType.APPLICATION_JSON).content(NTN_B_2031).param("limit", "ten")),
                "limit", "TYPE");
    }

    @Test
    void aHeaderThatBreaksItsPatternIsNamedAsItTravels() throws Exception {
        assertInvalid(send(put(PROBE).contentType(MediaType.APPLICATION_JSON).content(NTN_B_2031).header("If-Match", "*")),
                "If-Match", "FORMAT");
    }

    @Test
    void aMissingParameterIsRequired() throws Exception {
        assertInvalid(send(get(PROBE)), "calculationDate", "REQUIRED");
    }

    @Test
    void aBodyThatIsNotJsonBreaksItsFormat() throws Exception {
        assertInvalid(replaceWith("code=NTN-B"), "body", "FORMAT");
    }

    @Test
    void listsEveryWrongFieldOfTheBodyAtOnce() throws Exception {
        replaceWith(NTN_B_2031.replace("NTN-B-150531", "ntn-b").replace("NTN-B May 2031", " "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasSize(2)))
                .andExpect(jsonPath("$.errors[?(@.field == 'code')].reason").value("FORMAT"))
                .andExpect(jsonPath("$.errors[?(@.field == 'name')].reason").value("FORMAT"));
    }

    @Test
    void aBrokenRuleAnswers422WithItsTypeAndEachValueOfItsMessageInAField() throws Exception {
        send(get("/registry/probes/broken-rule"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/event-out-of-term"))
                .andExpect(jsonPath("$.title").value("Event out of term"))
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.detail").value(containsString("Please move or remove it.")))
                .andExpect(jsonPath("$.eventDate").value("2031-05-15"));
    }

    @Test
    void aConflictWithAnotherRecordAnswers409WithItsTypeAndItsFields() throws Exception {
        send(get("/registry/probes/code-taken"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/code-taken"))
                .andExpect(jsonPath("$.code").value("NTN-B"))
                .andExpect(jsonPath("$.modalityId").value("019b2f6e-7c1a-7000-8000-000000000002"))
                .andExpect(jsonPath("$.updatedBy").value("maria"))
                .andExpect(jsonPath("$.updatedAt").value("2026-03-02T14:30:00Z"));
    }

    @Test
    void aChangeOverAStaleVersionAnswers412WithBothVersionsAndWhoSavedTheCurrentOne() throws Exception {
        send(get("/registry/probes/stale-version"))
                .andExpect(status().isPreconditionFailed())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/version-conflict"))
                .andExpect(jsonPath("$.readVersion").value(3))
                .andExpect(jsonPath("$.currentVersion").value(4))
                .andExpect(jsonPath("$.updatedBy").value("maria"))
                .andExpect(jsonPath("$.updatedAt").value("2026-03-02T14:30:00Z"));
    }

    @Test
    void aFieldOfAVersionConflictWithoutAValueTravelsAsNull() throws Exception {
        send(get("/registry/probes/missing-value"))
                .andExpect(status().isPreconditionFailed())
                .andExpect(jsonPath("$.readVersion").value(3))
                .andExpect(jsonPath("$.currentVersion").value(nullValue()))
                .andExpect(jsonPath("$", hasKey("currentVersion")))
                .andExpect(jsonPath("$", hasKey("updatedBy")))
                .andExpect(jsonPath("$", hasKey("updatedAt")));
    }

    @Test
    void aChangeWithoutItsConditionAnswers428() throws Exception {
        send(put("/registry/probes/condition"))
                .andExpect(status().isPreconditionRequired())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/precondition-required"));

        send(put("/registry/probes/condition").header("If-Match", "\"3\"")).andExpect(status().isOk());
    }

    @Test
    void aConditionThatWouldSkipTheCheckOfTheVersionIsMalformedEvenWithoutASchemaToRefuseIt() throws Exception {
        assertInvalid(send(put("/registry/probes/condition").header("If-Match", "*")), "If-Match", "FORMAT");
    }

    @Test
    void aRecordThatDoesNotExistAnswers404() throws Exception {
        send(get("/registry/probes/missing-record"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/not-found"));
    }

    @Test
    void aDefectAnswers500AndSaysNothingOfItsCause() throws Exception {
        send(get("/registry/probes/defect"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/internal-error"))
                .andExpect(content().string(not(containsString("hunter2"))));
    }

    @Test
    void aPathWithoutAResourceAnswers404() throws Exception {
        send(get("/registry/nothing"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/not-found"));
    }
}
