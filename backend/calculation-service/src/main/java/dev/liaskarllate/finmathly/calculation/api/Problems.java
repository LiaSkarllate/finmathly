package dev.liaskarllate.finmathly.calculation.api;

import java.net.URI;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

public final class Problems {

    private Problems() {
    }

    /**
     * Builds the Problem Details of an error of the contract.
     *
     * @param type   the name of the error, such as event-out-of-term, which becomes /problems/event-out-of-term
     * @param detail what happened, in English, for the logs and the bank systems
     * @param fields the values of the message, each under the name it has in the contract
     */
    public static ProblemDetail of(HttpStatus status, String type, String detail, Map<String, ?> fields) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create("/problems/" + type));
        problem.setTitle(titleOf(type));
        fields.forEach(problem::setProperty);
        return problem;
    }

    private static String titleOf(String type) {
        String words = type.replace('-', ' ');
        return Character.toUpperCase(words.charAt(0)) + words.substring(1);
    }
}
