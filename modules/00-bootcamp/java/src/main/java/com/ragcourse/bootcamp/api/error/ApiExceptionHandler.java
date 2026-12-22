package com.ragcourse.bootcamp.api.error;

import com.ragcourse.bootcamp.domain.error.DomainValidationException;
import com.ragcourse.bootcamp.domain.error.LlmException;
import com.ragcourse.bootcamp.domain.error.RetryExhaustedException;
import com.ragcourse.bootcamp.domain.error.TransientLlmException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Maps exceptions to RFC 9457 {@code application/problem+json} responses.
 *
 * <p>Invalid requests return 422 (not Spring's default 400) so that both tracks honour
 * the same shared API contract.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);
    private static final HttpStatusCode UNPROCESSABLE = HttpStatusCode.valueOf(422);
    private static final String INVALID = "Invalid request";

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> Map.of("field", e.getField(),
                        "message", Objects.requireNonNullElse(e.getDefaultMessage(), "invalid value")))
                .toList();
        return invalid(request, "The request failed validation.", errors);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return invalid(request, "The request failed validation.", List.of());
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return invalid(request, "The request body is missing or is not valid JSON.",
                List.of(Map.of("field", "body", "message", "malformed or unreadable JSON")));
    }

    @ExceptionHandler(DomainValidationException.class)
    ResponseEntity<Object> onDomainValidation(DomainValidationException ex, WebRequest request) {
        return problem(UNPROCESSABLE, INVALID, ex.getMessage(), request);
    }

    @ExceptionHandler({TransientLlmException.class, RetryExhaustedException.class})
    ResponseEntity<Object> onProviderUnavailable(LlmException ex, WebRequest request) {
        log.warn("LLM provider unavailable: {}", ex.getMessage());
        return problem(HttpStatusCode.valueOf(503), "LLM provider unavailable", ex.getMessage(), request);
    }

    @ExceptionHandler(LlmException.class)
    ResponseEntity<Object> onProviderError(LlmException ex, WebRequest request) {
        log.error("LLM provider error: {}", ex.getMessage());
        return problem(HttpStatusCode.valueOf(502), "LLM provider error", ex.getMessage(), request);
    }

    private ResponseEntity<Object> invalid(WebRequest request, String detail, List<Map<String, String>> errors) {
        ResponseEntity<Object> response = problem(UNPROCESSABLE, INVALID, detail, request);
        ((ProblemDetail) Objects.requireNonNull(response.getBody())).setProperty("errors", errors);
        return response;
    }

    private static ResponseEntity<Object> problem(HttpStatusCode status, String title, String detail,
            WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        if (request instanceof ServletWebRequest servlet) {
            problem.setInstance(URI.create(servlet.getRequest().getRequestURI()));
        }
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(problem);
    }
}
