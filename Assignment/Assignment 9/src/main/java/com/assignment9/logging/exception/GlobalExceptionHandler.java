package com.assignment9.logging.exception;

import com.assignment9.logging.filter.CorrelationIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        // Log field names and messages only — never rejected values (may contain passwords or PII)
        List<String> fields = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .toList();

        log.warn("event=validation_failed path={} fields={}", request.getRequestURI(), fields);

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Request validation failed");
        problem.setProperty("errors", fields);
        problem.setProperty("correlationId", request.getAttribute(CorrelationIdFilter.CORRELATION_ID_HEADER));
        return problem;
    }

    @ExceptionHandler(ServiceFailureException.class)
    public ProblemDetail handleServiceFailure(ServiceFailureException ex, HttpServletRequest request) {
        Object corrId = request.getAttribute(CorrelationIdFilter.CORRELATION_ID_HEADER);
        log.error("event=service_failure path={} corrId={} reason={}",
                request.getRequestURI(), corrId, ex.getMessage(), ex);

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Service temporarily unavailable. Reference correlationId: " + corrId
        );
        problem.setProperty("correlationId", corrId);
        return problem;
    }
}
