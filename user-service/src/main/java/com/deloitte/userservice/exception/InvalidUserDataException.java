package com.deloitte.userservice.exception;

public class InvalidUserDataException extends RuntimeException {

    public InvalidUserDataException(String message) {
        super(message);
    }

    public InvalidUserDataException(String field, String reason) {
        super("Invalid user data - " + field + ": " + reason);
    }
}
