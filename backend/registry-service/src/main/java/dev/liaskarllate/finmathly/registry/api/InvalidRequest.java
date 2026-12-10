package dev.liaskarllate.finmathly.registry.api;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

public record InvalidRequest(List<FieldError> errors) {

    public enum Reason {
        REQUIRED, FORMAT, TYPE, MINIMUM, MAXIMUM, LENGTH, ENUM, UNKNOWN;

        /** Returns the reason of the constraint of Bean Validation with this name, such as NotNull. */
        static Reason ofConstraint(String constraint) {
            return switch (constraint) {
                case "NotNull" -> REQUIRED;
                case "Pattern" -> FORMAT;
                case "Size" -> LENGTH;
                case "Min", "DecimalMin" -> MINIMUM;
                case "Max", "DecimalMax" -> MAXIMUM;
                default -> UNKNOWN;
            };
        }
    }

    /** @param field the JSON path or the parameter, such as events[2].eventDate */
    public record FieldError(String field, Reason reason) {
    }

    public InvalidRequest(String field, Reason reason) {
        this(List.of(new FieldError(field, reason)));
    }

    public ProblemDetail toProblem() {
        return Problems.of(HttpStatus.BAD_REQUEST, "invalid-request",
                "The request is malformed. Please correct the fields listed in errors.", Map.of("errors", errors));
    }
}
