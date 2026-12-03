package com.example.svanernesentreprisebackend.exception;

public class JobTypeNotFoundException extends RuntimeException {
    public JobTypeNotFoundException(String message) {
        super(message);
    }
}
