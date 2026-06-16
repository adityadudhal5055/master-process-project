package com.example.masterservice.exception;

public class CircularDependencyException extends RuntimeException {

    public CircularDependencyException(String operationName) {
        super("Circular dependency detected. Operation '" + operationName
                + "' cannot be added as a child because it already exists in the ancestor chain.");
    }
}
