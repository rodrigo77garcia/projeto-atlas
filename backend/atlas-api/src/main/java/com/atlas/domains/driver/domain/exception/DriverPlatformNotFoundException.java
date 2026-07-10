package com.atlas.domains.driver.domain.exception;

import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public class DriverPlatformNotFoundException extends BusinessException {

    public DriverPlatformNotFoundException(String message) {
        super(ErrorCode.DRIVER_004, HttpStatus.NOT_FOUND, message);
    }
}
