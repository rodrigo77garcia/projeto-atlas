package com.atlas.domains.driver.domain.exception;

import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public class RideNotFoundException extends BusinessException {

    public RideNotFoundException(String message) {
        super(ErrorCode.DRIVER_005, HttpStatus.NOT_FOUND, message);
    }
}
