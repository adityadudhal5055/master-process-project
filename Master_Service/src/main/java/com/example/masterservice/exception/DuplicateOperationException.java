package com.example.masterservice.exception;

public class DuplicateOperationException extends RuntimeException {

    public DuplicateOperationException(String operationName) {
        super("Duplicate operation detected. Operation '" + operationName + "' is already present in this process.");
    }

    public DuplicateOperationException(String operationName, String parentName) {
        super("Operation '" + operationName + "' is already added under parent operation '" + parentName + "'.");
    }
}
