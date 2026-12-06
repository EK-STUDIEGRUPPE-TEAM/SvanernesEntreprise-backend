package com.example.svanernesentreprisebackend.exception;

public class EstimateAlreadyInUseException extends RuntimeException {
    public EstimateAlreadyInUseException(String message) {
        super(message);
    }
}
