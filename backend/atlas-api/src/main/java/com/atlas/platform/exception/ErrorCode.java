package com.atlas.platform.exception;

public enum ErrorCode {

    // Used when a user registration conflicts with an existing identity record.
    IDENTITY_001("User already exists"),

    // Used when a requested identity user cannot be found.
    IDENTITY_002("User not found"),

    // Used when identity credentials are invalid during authentication.
    IDENTITY_003("Invalid credentials"),

    // Used when request validation fails before business processing.
    VALIDATION_001("Validation failed"),

    // Used when an unexpected system error occurs.
    SYSTEM_001("Unexpected system error");

    private final String defaultError;

    ErrorCode(String defaultError) {
        this.defaultError = defaultError;
    }

    public String defaultError() {
        return defaultError;
    }
}
