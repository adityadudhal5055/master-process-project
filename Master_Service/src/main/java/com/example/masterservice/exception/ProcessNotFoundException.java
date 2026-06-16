package com.example.masterservice.exception;

public class ProcessNotFoundException extends RuntimeException {

    public ProcessNotFoundException(String processId) {
        super("Process " + processId + " not found.");
    }
}
