package com.atlas.platform.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

class ValidationExceptionTest {

    @Test
    void createsValidationExceptionWithStandardMetadata() {
        ValidationException exception = new ValidationException("Invalid request.");

        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_001);
        assertThat(exception.getHttpStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(exception.getError()).isEqualTo("Validation failed");
        assertThat(exception.getMessage()).isEqualTo("Invalid request.");
    }
}
