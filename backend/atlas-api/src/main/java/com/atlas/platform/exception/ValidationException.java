package com.atlas.platform.exception;

import org.springframework.http.HttpStatus;

public class ValidationException extends BusinessException {

    public ValidationException(String message) {
        super(ErrorCode.VALIDATION_001, HttpStatus.BAD_REQUEST, message);
    }
}
