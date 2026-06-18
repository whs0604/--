package com.travel.ai;

public class AiClientException extends Exception {
    private final int statusCode;

    public AiClientException(String message) {
        this(message, 0);
    }

    public AiClientException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public AiClientException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 0;
    }

    public int getStatusCode() { return statusCode; }
}
