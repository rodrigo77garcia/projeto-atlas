package com.atlas.domains.driver.domain.exception;

import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public class FuelRecordNotFoundException extends BusinessException {

    public FuelRecordNotFoundException(String message) {
        super(ErrorCode.DRIVER_007, HttpStatus.NOT_FOUND, message);
    }
}
