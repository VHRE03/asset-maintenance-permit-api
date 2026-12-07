package com.aerogate.permit.exception;

import lombok.Getter;

/**
 * Thrown when a domain business rule is violated (e.g. permit policy limits).
 *
 * <p>Mapped to HTTP 422 (RFC 7807 Problem Detail) by
 * {@link GlobalExceptionHandler}. The optional {@code ruleCode} is exposed in the
 * problem detail so clients can react to specific rules programmatically.</p>
 */
@Getter
public class BusinessRuleException extends RuntimeException {

    /** Stable machine-readable identifier of the violated rule (may be {@code null}). */
    private final String ruleCode;

    public BusinessRuleException(String message) {
        this(null, message);
    }

    public BusinessRuleException(String ruleCode, String message) {
        super(message);
        this.ruleCode = ruleCode;
    }
}
