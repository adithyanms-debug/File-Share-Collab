package com.example.FileShareCollab.exception;

public class StorageLimitExceedException extends Exception{
    public StorageLimitExceedException(String message) {
        super(message);
    }
}
