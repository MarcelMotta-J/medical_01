package com.marcel.medical_01.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.LinkedHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;

import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PatientNotFoundException.class)
    public ResponseEntity<Void> handlePatientNotFound(
            PatientNotFoundException exception) {

        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(
            MethodArgumentNotValidException exception) {

        // Collect field validation errors
        Map<String, String> errors = new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.put(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        // Build the response body
        Map<String, Object> body = Map.of(
                "errors", errors
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(body);
    }

    @ExceptionHandler(DoctorNotFoundException.class)
    public ResponseEntity<Void> handleDoctorNotFound(
            DoctorNotFoundException exception) {

        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgumentException(
            IllegalArgumentException exception) {

        // Build the response body with the error message
        Map<String, String> body = Map.of(
                "message", exception.getMessage()
        );

        // Return HTTP 400 Bad Request
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(body);
    }

    @ExceptionHandler(BusinessValidationException.class)
    public ResponseEntity<Map<String, String>> handleBusinessValidationException(
            BusinessValidationException exception) {

        // Build the response body with the error message
        Map<String, String> body =
                Map.of("message", exception.getMessage());

        // Return HTTP 400 Bad Request
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // Handle invalid request parameter types
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> handleTypeMismatchException(
            MethodArgumentTypeMismatchException exception) {

        // Define a default validation message
        String errorMessage = "Invalid request parameter.";

        // Customize the message for the specialty ID parameter
        if ("specialtyId".equals(exception.getName())) {
            errorMessage = "Specialty ID must be a valid number.";
        }

        // Build the response body with the error message
        Map<String, String> body = Map.of("message", errorMessage);

        // Return HTTP 400 Bad Request
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }
}
