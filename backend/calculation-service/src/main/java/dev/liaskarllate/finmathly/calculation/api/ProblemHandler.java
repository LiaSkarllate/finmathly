package dev.liaskarllate.finmathly.calculation.api;

import java.util.Map;

import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import dev.liaskarllate.finmathly.calculation.access.AccessConfiguration;
import dev.liaskarllate.finmathly.calculation.api.InvalidRequest.Reason;
import dev.liaskarllate.finmathly.calculation.rejection.NotCalculableException;
import dev.liaskarllate.finmathly.calculation.security.SecurityNotFoundException;

@RestControllerAdvice
public class ProblemHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(NotCalculableException.class)
    ResponseEntity<ProblemDetail> notCalculable(NotCalculableException rejection) {
        return ResponseEntity.unprocessableContent()
                .body(Problems.of(HttpStatus.UNPROCESSABLE_CONTENT, rejection.getType(), rejection.getMessage(), rejection.getFields()));
    }

    @ExceptionHandler(SecurityNotFoundException.class)
    ResponseEntity<ProblemDetail> securityNotFound(SecurityNotFoundException notFound) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Problems.of(HttpStatus.NOT_FOUND, "not-found", notFound.getMessage(), Map.of()));
    }

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ProblemDetail> unauthenticated(AuthenticationException unauthenticated) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Problems.of(HttpStatus.UNAUTHORIZED, "unauthenticated",
                        "The call has no valid access token. Please obtain a new access token and send the call again.",
                        Map.of()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ProblemDetail> forbidden(AccessDeniedException forbidden) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Problems.of(HttpStatus.FORBIDDEN, "forbidden",
                        "The access token lacks the scope " + AccessConfiguration.SCOPE + ", which this operation needs."
                                + " Please ask for an account with that scope.",
                        Map.of("scope", AccessConfiguration.SCOPE)));
    }

    // The cause goes only to the logs, so that the response never shows the inside of the service.
    @ExceptionHandler(Exception.class)
    ResponseEntity<ProblemDetail> defect(Exception defect) {
        logger.error("The service failed for a reason that the request did not cause", defect);

        return ResponseEntity.internalServerError()
                .body(Problems.of(HttpStatus.INTERNAL_SERVER_ERROR, "internal-error",
                        "The service failed for a reason that the request did not cause. Please try again later.", Map.of()));
    }

    @Override
    protected ResponseEntity<Object> handleNoResourceFoundException(NoResourceFoundException notFound, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = Problems.of(HttpStatus.NOT_FOUND, "not-found",
                "No resource has this path. Please check the path of the call.", Map.of());

        return handleExceptionInternal(notFound, problem, headers, status, request);
    }

    // A parameter of this API is a date, an id or a decimal, so one that cannot be read is in another format.
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException mismatch, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        String parameter = mismatch instanceof MethodArgumentTypeMismatchException argument ? argument.getName()
                : mismatch.getPropertyName();

        return invalidRequest(mismatch, new InvalidRequest(parameter, Reason.FORMAT), headers, request);
    }

    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(MissingServletRequestParameterException missing,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return invalidRequest(missing, new InvalidRequest(missing.getParameterName(), Reason.REQUIRED), headers, request);
    }

    private ResponseEntity<Object> invalidRequest(Exception cause, InvalidRequest invalid, HttpHeaders headers, WebRequest request) {
        return handleExceptionInternal(cause, invalid.toProblem(), headers, HttpStatus.BAD_REQUEST, request);
    }
}
