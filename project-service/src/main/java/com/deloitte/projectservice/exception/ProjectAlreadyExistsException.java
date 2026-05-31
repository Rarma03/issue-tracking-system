package com.deloitte.projectservice.exception;

public class ProjectAlreadyExistsException extends RuntimeException {

    public ProjectAlreadyExistsException(String message) {
        super(message);
    }

    public ProjectAlreadyExistsException(String projectName, boolean byName) {
        super("Project already exists with name: " + projectName);
    }
}
