package com.deloitte.projectservice.exception;

public class ProjectNotFoundException extends RuntimeException {

    public ProjectNotFoundException(String message) {
        super(message);
    }

    public ProjectNotFoundException(Long projectId) {
        super("Project not found with ID: " + projectId);
    }
}
