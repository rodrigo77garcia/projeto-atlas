package com.atlas.domains.finance.domain.exception;

import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public class FinancialCategoryNotFoundException extends BusinessException {

    public FinancialCategoryNotFoundException(String message) {
        super(ErrorCode.FINANCE_002, HttpStatus.NOT_FOUND, message);
    }
}
