package com.atlas.domains.identity.domain.exception;

import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public class UserNotFoundException extends BusinessException {

    public UserNotFoundException(String message) {
        super(ErrorCode.IDENTITY_002, HttpStatus.NOT_FOUND, message);
    }
}
