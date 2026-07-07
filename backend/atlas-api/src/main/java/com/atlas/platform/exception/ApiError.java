package com.atlas.platform.exception;

import java.time.Instant;

public record ApiError(
        Instant timestamp,
        int status,
        String code,
        String error,
        String message,
        String path,
        String traceId) {
}
