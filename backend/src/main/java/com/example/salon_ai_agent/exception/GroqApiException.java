package com.example.salon_ai_agent.exception;

public class GroqApiException extends RuntimeException {

    public GroqApiException(String message, Throwable cause) {
        super(message, cause);
    }
}