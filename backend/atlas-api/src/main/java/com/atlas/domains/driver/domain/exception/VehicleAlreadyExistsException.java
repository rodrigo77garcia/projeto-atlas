package com.atlas.domains.driver.domain.exception;

import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public class VehicleAlreadyExistsException extends BusinessException {

    public VehicleAlreadyExistsException(String message) {
        super(ErrorCode.DRIVER_001, HttpStatus.CONFLICT, message);
    }
}
