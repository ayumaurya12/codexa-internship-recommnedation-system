package com.codexa.exception;

public class AuthException extends CodexaException {
    private final int status;

    public AuthException(String message) {
        this(401, message);
    }

    public AuthException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int status() {
        return status;
    }
}
