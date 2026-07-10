package com.atlas.domains.driver.domain.exception;

import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public class VehicleNotFoundException extends BusinessException {

    public VehicleNotFoundException(String message) {
        super(ErrorCode.DRIVER_002, HttpStatus.NOT_FOUND, message);
    }
}
