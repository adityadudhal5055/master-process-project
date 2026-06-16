package com.example.masterservice.exception;

public class OperationNotFoundException extends RuntimeException {

    public OperationNotFoundException(String operationCode) {
        super("Operation " + operationCode + " not found.");
    }
}
