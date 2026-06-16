package com.example.masterservice.exception;

public class DuplicateSequenceException extends RuntimeException {

    public DuplicateSequenceException() {
        super("Duplicate sequence number found at same hierarchy level.");
    }
}
