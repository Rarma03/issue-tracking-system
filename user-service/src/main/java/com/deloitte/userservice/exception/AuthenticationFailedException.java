package com.deloitte.userservice.exception;

public class AuthenticationFailedException extends RuntimeException {

    public AuthenticationFailedException() {
        super("Authentication failed. Invalid email or password.");
    }

    public AuthenticationFailedException(String message) {
        super(message);
    }
}
