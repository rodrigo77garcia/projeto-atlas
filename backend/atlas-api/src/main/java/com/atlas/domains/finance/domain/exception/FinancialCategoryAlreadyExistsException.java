package com.atlas.domains.finance.domain.exception;

import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public class FinancialCategoryAlreadyExistsException extends BusinessException {

    public FinancialCategoryAlreadyExistsException(String message) {
        super(ErrorCode.FINANCE_001, HttpStatus.CONFLICT, message);
    }
}
