package com.marcel.medical_01.exception;

public class BusinessValidationException extends RuntimeException{

    // Create a business validation exception with a custom message
    public BusinessValidationException(String message) {
        super(message);
    }
}
