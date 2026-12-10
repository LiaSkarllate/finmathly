package dev.liaskarllate.finmathly.calculation.api;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

record InvalidRequest(String parameter, Reason reason) {

    // The two reasons of the contract that a request without a body can have.
    enum Reason {
        REQUIRED, FORMAT
    }

    ProblemDetail toProblem() {
        return Problems.of(HttpStatus.BAD_REQUEST, "invalid-request",
                "The request is malformed. Please correct the fields listed in errors.",
                Map.of("errors", List.of(Map.of("field", parameter, "reason", reason))));
    }
}
