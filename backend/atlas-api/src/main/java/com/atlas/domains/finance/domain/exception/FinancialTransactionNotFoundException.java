package com.atlas.domains.finance.domain.exception;

import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public class FinancialTransactionNotFoundException extends BusinessException {

    public FinancialTransactionNotFoundException(String message) {
        super(ErrorCode.FINANCE_003, HttpStatus.NOT_FOUND, message);
    }
}
