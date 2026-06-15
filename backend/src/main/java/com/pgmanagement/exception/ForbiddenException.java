package com.pgmanagement.exception;

/** Thrown when the caller is authenticated but not allowed to act on the target resource. Mapped to HTTP 403. */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
