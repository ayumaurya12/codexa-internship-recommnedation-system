package com.codexa.exception;

public class CodexaException extends RuntimeException {
    public CodexaException(String message) {
        super(message);
    }

    public CodexaException(String message, Throwable cause) {
        super(message, cause);
    }
}
