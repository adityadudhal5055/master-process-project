package com.example.masterservice.exception;

public class OperationAlreadyExistsException extends RuntimeException {

    public OperationAlreadyExistsException(String operationName) {
        super("Operation " + operationName + " already exists.");
    }
}
