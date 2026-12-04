package labs.breaking.app.web;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.StatusCode;
import labs.breaking.app.chat.InvalidModelOutputException;
import labs.breaking.app.llm.LlmUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(InvalidModelOutputException.class)
    public ProblemDetail invalidModelOutput(InvalidModelOutputException e) {
        return problem(HttpStatus.BAD_GATEWAY, "invalid-model-output", e);
    }

    @ExceptionHandler(LlmUnavailableException.class)
    public ProblemDetail llmUnavailable(LlmUnavailableException e) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "llm-unavailable", e);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail unreadable(HttpMessageNotReadableException e) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Malformed request body");
        detail.setTitle("bad-request");
        return detail;
    }

    @ExceptionHandler(RuntimeException.class)
    public ProblemDetail unexpected(RuntimeException e) {
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "internal-error", e);
    }

    private static ProblemDetail problem(HttpStatus status, String type, RuntimeException e) {
        log.error("Chat request failed: {}", type, e);
        Span span = Span.current();
        span.recordException(e);
        span.setStatus(StatusCode.ERROR, type);
        span.setAttribute("error.type", type);
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(status, e.getMessage());
        detail.setTitle(type);
        return detail;
    }
}
