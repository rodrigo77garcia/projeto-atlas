package com.atlas.platform.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    ResponseEntity<ApiError> handleBusinessException(BusinessException exception, HttpServletRequest request) {
        ApiError apiError = buildApiError(
                exception.getHttpStatus(),
                exception.getErrorCode(),
                exception.getError(),
                exception.getMessage(),
                request);

        return ResponseEntity.status(exception.getHttpStatus()).body(apiError);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpServletRequest request) {
        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));

        ApiError apiError = buildApiError(
                HttpStatus.BAD_REQUEST,
                ErrorCode.VALIDATION_001,
                ErrorCode.VALIDATION_001.defaultError(),
                message,
                request);

        return ResponseEntity.badRequest().body(apiError);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<ApiError> handleConstraintViolation(
            ConstraintViolationException exception,
            HttpServletRequest request) {
        String message = exception.getConstraintViolations()
                .stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .collect(Collectors.joining("; "));

        ApiError apiError = buildApiError(
                HttpStatus.BAD_REQUEST,
                ErrorCode.VALIDATION_001,
                ErrorCode.VALIDATION_001.defaultError(),
                message,
                request);

        return ResponseEntity.badRequest().body(apiError);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiError> handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception,
            HttpServletRequest request) {
        ApiError apiError = buildApiError(
                HttpStatus.BAD_REQUEST,
                ErrorCode.VALIDATION_001,
                ErrorCode.VALIDATION_001.defaultError(),
                "Request body is invalid or malformed.",
                request);

        return ResponseEntity.badRequest().body(apiError);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> handleUnexpectedException(Exception exception, HttpServletRequest request) {
        LOGGER.error("Unexpected error while processing {}", request.getRequestURI(), exception);
        ApiError apiError = buildApiError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ErrorCode.SYSTEM_001,
                ErrorCode.SYSTEM_001.defaultError(),
                "An unexpected error occurred.",
                request);

        return ResponseEntity.internalServerError().body(apiError);
    }

    private ApiError buildApiError(
            HttpStatus status,
            ErrorCode code,
            String error,
            String message,
            HttpServletRequest request) {
        return new ApiError(
                Instant.now(),
                status.value(),
                code.name(),
                error,
                message,
                request.getRequestURI(),
                UUID.randomUUID().toString());
    }
}
