package com.atlas.domains.driver.domain.exception;

import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public class InvalidRideStatusTransitionException extends BusinessException {

    public InvalidRideStatusTransitionException(String message) {
        super(ErrorCode.DRIVER_006, HttpStatus.CONFLICT, message);
    }
}
