package com.deloitte.issueservice.exception;

public class IssueNotFoundException extends RuntimeException {

    public IssueNotFoundException(String message) {
        super(message);
    }

    public IssueNotFoundException(Long issueId) {
        super("Issue not found with ID: " + issueId);
    }
}
