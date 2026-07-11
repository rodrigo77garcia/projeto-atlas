package com.atlas.domains.driver.domain.exception;

import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public class MaintenanceRecordNotFoundException extends BusinessException {

    public MaintenanceRecordNotFoundException(String message) {
        super(ErrorCode.DRIVER_008, HttpStatus.NOT_FOUND, message);
    }
}
