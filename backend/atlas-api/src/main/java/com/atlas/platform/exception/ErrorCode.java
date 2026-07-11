package com.atlas.platform.exception;

public enum ErrorCode {

    // Used when a user registration conflicts with an existing identity record.
    IDENTITY_001("User already exists"),

    // Used when a requested identity user cannot be found.
    IDENTITY_002("User not found"),

    // Used when identity credentials are invalid during authentication.
    IDENTITY_003("Invalid credentials"),

    // Used when a finance category conflicts with an existing category owned by the same user.
    FINANCE_001("Financial category already exists"),

    // Used when a requested finance category cannot be found for the authenticated user.
    FINANCE_002("Financial category not found"),

    // Used when a requested finance transaction cannot be found for the authenticated user.
    FINANCE_003("Financial transaction not found"),

    // Used when a finance transaction references a category that cannot receive new transactions.
    FINANCE_004("Financial category cannot receive transactions"),

    // Used when a system-managed finance category is modified through the public CRUD flow.
    FINANCE_005("Technical financial category cannot be modified"),

    // Used when a vehicle conflicts with an existing vehicle plate owned by the same user.
    DRIVER_001("Vehicle already exists"),

    // Used when a requested vehicle cannot be found for the authenticated user.
    DRIVER_002("Vehicle not found"),

    // Used when a driver platform conflicts with an existing platform owned by the same user.
    DRIVER_003("Driver platform already exists"),

    // Used when a requested driver platform cannot be found for the authenticated user.
    DRIVER_004("Driver platform not found"),

    // Used when a requested ride cannot be found for the authenticated user.
    DRIVER_005("Ride not found"),

    // Used when a ride status transition is not allowed.
    DRIVER_006("Invalid ride status transition"),

    // Used when a requested fuel record cannot be found for the authenticated user.
    DRIVER_007("Fuel record not found"),

    // Used when a requested maintenance record cannot be found for the authenticated user.
    DRIVER_008("Maintenance record not found"),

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
