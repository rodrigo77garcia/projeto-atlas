package com.atlas.domains.identity.domain.exception;

public class UserNotFoundException extends IdentityException {

    public UserNotFoundException(String message) {
        super(message);
    }
}
