package dev.liaskarllate.finmathly.registry.api;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.springframework.beans.TypeMismatchException;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.Errors;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import dev.liaskarllate.finmathly.registry.access.Scope;
import dev.liaskarllate.finmathly.registry.api.InvalidRequest.FieldError;
import dev.liaskarllate.finmathly.registry.api.InvalidRequest.Reason;
import dev.liaskarllate.finmathly.registry.rule.BrokenRuleException;
import dev.liaskarllate.finmathly.registry.rule.ConflictException;
import dev.liaskarllate.finmathly.registry.version.VersionConflictException;
import jakarta.servlet.http.HttpServletRequest;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.exc.InvalidFormatException;
import tools.jackson.databind.exc.InvalidNullException;
import tools.jackson.databind.exc.MismatchedInputException;
import tools.jackson.databind.exc.ValueInstantiationException;

@RestControllerAdvice
public class ProblemHandler extends ResponseEntityExceptionHandler {

    private static final String WHOLE_BODY = "body";

    @ExceptionHandler(BrokenRuleException.class)
    ResponseEntity<ProblemDetail> brokenRule(BrokenRuleException broken) {
        return ResponseEntity.unprocessableContent()
                .body(Problems.of(HttpStatus.UNPROCESSABLE_CONTENT, broken.getType(), broken.getMessage(), broken.getFields()));
    }

    @ExceptionHandler(ConflictException.class)
    ResponseEntity<ProblemDetail> conflict(ConflictException conflict) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Problems.of(HttpStatus.CONFLICT, conflict.getType(), conflict.getMessage(), conflict.getFields()));
    }

    @ExceptionHandler(VersionConflictException.class)
    ResponseEntity<ProblemDetail> versionConflict(VersionConflictException conflict) {
        // A field without a value still travels, as null, so the map cannot be one that refuses null.
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("readVersion", conflict.getReadVersion());
        fields.put("currentVersion", conflict.getCurrentVersion());
        fields.put("updatedBy", conflict.getUpdatedBy());
        fields.put("updatedAt", conflict.getUpdatedAt());

        return ResponseEntity.status(HttpStatus.PRECONDITION_FAILED)
                .body(Problems.of(HttpStatus.PRECONDITION_FAILED, "version-conflict", conflict.getMessage(), fields));
    }

    @ExceptionHandler(PreconditionRequiredException.class)
    ResponseEntity<ProblemDetail> preconditionRequired(PreconditionRequiredException required) {
        return ResponseEntity.status(HttpStatus.PRECONDITION_REQUIRED)
                .body(Problems.of(HttpStatus.PRECONDITION_REQUIRED, "precondition-required", required.getMessage(), Map.of()));
    }

    @ExceptionHandler(InvalidRequestException.class)
    ResponseEntity<ProblemDetail> invalidRequest(InvalidRequestException invalid) {
        return ResponseEntity.badRequest().body(invalid.getInvalid().toProblem());
    }

    @ExceptionHandler(RecordNotFoundException.class)
    ResponseEntity<ProblemDetail> recordNotFound(RecordNotFoundException notFound) {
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
    ResponseEntity<ProblemDetail> forbidden(AccessDeniedException forbidden, HttpServletRequest call) {
        String scope = Scope.neededBy(call).getName();

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Problems.of(HttpStatus.FORBIDDEN, "forbidden",
                        "The access token lacks the scope " + scope + ", which this operation needs."
                                + " Please ask for an account with that scope.",
                        Map.of("scope", scope)));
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

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException invalid, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        return invalidRequest(invalid, new InvalidRequest(fieldErrorsOfTheBody(invalid.getBindingResult())), headers, request);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException invalid,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<FieldError> errors = invalid.getParameterValidationResults().stream()
                .flatMap(ProblemHandler::fieldErrorsOfTheParameter)
                .toList();

        return invalidRequest(invalid, new InvalidRequest(errors), headers, request);
    }

    private static Stream<FieldError> fieldErrorsOfTheParameter(ParameterValidationResult result) {
        if (result instanceof ParameterErrors body) {
            return fieldErrorsOfTheBody(body).stream();
        }

        String parameter = nameInTheRequestOf(result.getMethodParameter());

        return result.getResolvableErrors().stream()
                .map(error -> new FieldError(parameter, Reason.ofConstraint(constraintOf(error))));
    }

    private static List<FieldError> fieldErrorsOfTheBody(Errors body) {
        return body.getFieldErrors().stream()
                .map(error -> new FieldError(error.getField(), Reason.ofConstraint(constraintOf(error))))
                .toList();
    }

    // The last code of an error of Bean Validation is the name of its constraint, such as NotNull.
    private static String constraintOf(MessageSourceResolvable error) {
        String[] codes = error.getCodes();
        return codes == null || codes.length == 0 ? "" : codes[codes.length - 1];
    }

    private static String nameInTheRequestOf(MethodParameter parameter) {
        RequestParam query = parameter.getParameterAnnotation(RequestParam.class);
        RequestHeader header = parameter.getParameterAnnotation(RequestHeader.class);
        PathVariable path = parameter.getParameterAnnotation(PathVariable.class);

        if (query != null) {
            return query.value();
        }

        if (header != null) {
            return header.value();
        }

        return path != null ? path.value() : parameter.getParameterName();
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException unreadable, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        InvalidRequest invalid = unreadable.getCause() instanceof DatabindException unbound
                ? new InvalidRequest(jsonPathOf(unbound), reasonOf(unbound))
                : new InvalidRequest(WHOLE_BODY, Reason.FORMAT);

        return invalidRequest(unreadable, invalid, headers, request);
    }

    private static Reason reasonOf(DatabindException unbound) {
        return switch (unbound) {
            case InvalidFormatException format -> isEnum(format.getTargetType()) ? Reason.ENUM : Reason.FORMAT;
            // A generated enumeration rejects a value outside its values when it is created.
            case ValueInstantiationException creation -> isEnum(creation.getType().getRawClass()) ? Reason.ENUM : Reason.FORMAT;
            // A null where the contract requires a value, such as a null among the events.
            case InvalidNullException absent -> Reason.REQUIRED;
            case MismatchedInputException missing when isMissingProperty(missing) -> Reason.REQUIRED;
            case MismatchedInputException mismatch -> Reason.TYPE;
            default -> Reason.UNKNOWN;
        };
    }

    // Jackson has no exception of its own for a required property that the body lacks, only this message.
    private static boolean isMissingProperty(MismatchedInputException mismatch) {
        return mismatch.getOriginalMessage().startsWith("Missing creator property");
    }

    private static boolean isEnum(Class<?> type) {
        return type != null && type.isEnum();
    }

    private static String jsonPathOf(JacksonException error) {
        StringBuilder path = new StringBuilder();

        for (JacksonException.Reference step : error.getPath()) {
            if (step.getPropertyName() == null) {
                path.append('[').append(step.getIndex()).append(']');
            } else {
                path.append(path.isEmpty() ? "" : ".").append(step.getPropertyName());
            }
        }

        return path.isEmpty() ? WHOLE_BODY : path.toString();
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException mismatch, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        String parameter = mismatch instanceof MethodArgumentTypeMismatchException argument
                ? nameInTheRequestOf(argument.getParameter())
                : mismatch.getPropertyName();
        Class<?> type = mismatch.getRequiredType();
        Reason reason = isEnum(type) ? Reason.ENUM
                : type != null && Number.class.isAssignableFrom(type) ? Reason.TYPE : Reason.FORMAT;

        return invalidRequest(mismatch, new InvalidRequest(parameter, reason), headers, request);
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
