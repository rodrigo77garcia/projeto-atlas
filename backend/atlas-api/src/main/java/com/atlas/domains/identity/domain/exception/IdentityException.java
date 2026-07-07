package com.atlas.domains.identity.domain.exception;

import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public class IdentityException extends BusinessException {

    public IdentityException(String message) {
        super(ErrorCode.IDENTITY_001, HttpStatus.CONFLICT, message);
    }
}
