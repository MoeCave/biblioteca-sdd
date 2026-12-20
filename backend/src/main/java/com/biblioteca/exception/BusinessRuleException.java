package com.biblioteca.exception;

public class BusinessRuleException extends RuntimeException {
    private final int status;

    public BusinessRuleException(String message, int status) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
