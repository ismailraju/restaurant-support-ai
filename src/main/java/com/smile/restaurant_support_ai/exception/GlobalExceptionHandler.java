package com.smile.restaurant_support_ai.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(
            MethodArgumentNotValidException ex
    ) {
        return ResponseEntity.badRequest().body(
                Map.of(
                        "error", "INVALID_REQUEST",
                        "message", "Please provide a valid message."
                )
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(
            Exception ex
    ) {
        return ResponseEntity.internalServerError().body(
                Map.of(
                        "error", "ASSISTANT_ERROR",
                        "message",
                        "Sorry, I cannot process your request right now."
                )
        );
    }
}