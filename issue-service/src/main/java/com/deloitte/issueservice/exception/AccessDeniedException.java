package com.deloitte.issueservice.exception;

public class AccessDeniedException extends RuntimeException {

    public AccessDeniedException(String message) {
        super(message);
    }

    public AccessDeniedException(String action, Long userId) {
        super("User " + userId + " does not have permission to " + action);
    }
}
