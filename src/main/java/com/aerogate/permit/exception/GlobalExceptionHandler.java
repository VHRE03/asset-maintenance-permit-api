package com.aerogate.permit.exception;

import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Global REST error handling based on RFC 7807 / RFC 9457 Problem Details.
 *
 * <p>Every error response is a {@link ProblemDetail} JSON document with
 * {@code type}, {@code title}, {@code status}, {@code detail} and a
 * {@code timestamp} property; validation errors additionally carry a map of
 * field-level messages.</p>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 404 - a resource referenced in the request does not exist. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleResourceNotFound(ResourceNotFoundException ex) {
        log.warn("Resource not found: {}", ex.getMessage());
        return problemDetail(HttpStatus.NOT_FOUND, "Resource not found", ex.getMessage());
    }

    /** 409 - uniqueness constraint violated. */
    @ExceptionHandler(DuplicateResourceException.class)
    public ProblemDetail handleDuplicateResource(DuplicateResourceException ex) {
        log.warn("Duplicate resource: {}", ex.getMessage());
        return problemDetail(HttpStatus.CONFLICT, "Duplicate resource", ex.getMessage());
    }

    /** 422 - a domain business rule was violated. */
    @ExceptionHandler(BusinessRuleException.class)
    public ProblemDetail handleBusinessRule(BusinessRuleException ex) {
        log.warn("Business rule violated: {}", ex.getMessage());
        ProblemDetail problem = problemDetail(HttpStatus.UNPROCESSABLE_ENTITY, "Business rule violation", ex.getMessage());
        if (ex.getRuleCode() != null) {
            problem.setProperty("ruleCode", ex.getRuleCode());
        }
        return problem;
    }

    /** 400 - request body validation failed ({@code @Valid} on a {@code @RequestBody} DTO). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            if (error instanceof FieldError fieldError) {
                fieldErrors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
            }
        });
        ProblemDetail problem = problemDetail(HttpStatus.BAD_REQUEST, "Validation failed", "One or more fields are invalid");
        problem.setProperty("fieldErrors", fieldErrors);
        return problem;
    }

    /** 400 - parameter/path-variable validation failed ({@code @Validated} on the controller class). */
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
        Map<String, String> violations = new LinkedHashMap<>();
        ex.getConstraintViolations().forEach(violation ->
                violations.put(violation.getPropertyPath().toString(), violation.getMessage()));
        ProblemDetail problem = problemDetail(HttpStatus.BAD_REQUEST, "Constraint violation", "One or more parameters are invalid");
        problem.setProperty("violations", violations);
        return problem;
    }

    /** 400 - malformed request body (unreadable JSON or wrong types). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableMessage(HttpMessageNotReadableException ex) {
        log.warn("Unreadable request body: {}", ex.getMessage());
        return problemDetail(HttpStatus.BAD_REQUEST, "Malformed request", "The request body is malformed or has an invalid format");
    }

    /** 404 - no endpoint is mapped for the requested URL. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ProblemDetail handleNoResourceFound(NoResourceFoundException ex) {
        return problemDetail(HttpStatus.NOT_FOUND, "Endpoint not found", "The requested endpoint does not exist");
    }

    /** 405 - HTTP verb not supported by the matched endpoint. */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ProblemDetail handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return problemDetail(HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed", ex.getMessage());
    }

    /** 500 - last-resort handler for unexpected errors; internal details are never leaked. */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unexpected error while processing the request", ex);
        return problemDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", "An unexpected error occurred. Please try again later");
    }

    private ProblemDetail problemDetail(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}
