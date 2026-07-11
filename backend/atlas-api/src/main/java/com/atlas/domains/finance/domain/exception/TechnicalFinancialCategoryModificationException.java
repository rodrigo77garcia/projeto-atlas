package com.atlas.domains.finance.domain.exception;

import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public class TechnicalFinancialCategoryModificationException extends BusinessException {

    public TechnicalFinancialCategoryModificationException(String message) {
        super(ErrorCode.FINANCE_005, HttpStatus.CONFLICT, message);
    }
}
