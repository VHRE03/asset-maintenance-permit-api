package com.aerogate.permit.exception;

/**
 * Thrown when a resource referenced by the request does not exist.
 *
 * <p>Mapped to HTTP 404 (RFC 7807 Problem Detail) by
 * {@link GlobalExceptionHandler}.</p>
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resourceName, Object resourceId) {
        super("%s with id '%s' was not found".formatted(resourceName, resourceId));
    }
}
