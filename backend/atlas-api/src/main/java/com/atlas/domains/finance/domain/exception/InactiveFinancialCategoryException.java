package com.atlas.domains.finance.domain.exception;

import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public class InactiveFinancialCategoryException extends BusinessException {

    public InactiveFinancialCategoryException(String message) {
        super(ErrorCode.FINANCE_004, HttpStatus.CONFLICT, message);
    }
}
