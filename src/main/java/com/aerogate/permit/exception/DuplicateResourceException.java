package com.aerogate.permit.exception;

/**
 * Thrown when an operation would create a resource that already exists
 * (uniqueness constraint violation).
 *
 * <p>Mapped to HTTP 409 (RFC 7807 Problem Detail) by
 * {@link GlobalExceptionHandler}.</p>
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }

    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super("%s already exists with %s '%s'".formatted(resourceName, fieldName, fieldValue));
    }
}
