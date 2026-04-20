package com.example.ebooklibrary.model;

/**
 * Result object emitted by login/register flows.
 */
public class AuthResult {

    private final boolean success;
    private final String message;
    private final long userId;

    public AuthResult(boolean success, String message, long userId) {
        this.success = success;
        this.message = message;
        this.userId = userId;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public long getUserId() {
        return userId;
    }
}
