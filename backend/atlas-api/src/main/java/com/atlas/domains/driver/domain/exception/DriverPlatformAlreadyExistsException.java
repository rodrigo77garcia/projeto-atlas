package com.atlas.domains.driver.domain.exception;

import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public class DriverPlatformAlreadyExistsException extends BusinessException {

    public DriverPlatformAlreadyExistsException(String message) {
        super(ErrorCode.DRIVER_003, HttpStatus.CONFLICT, message);
    }
}
