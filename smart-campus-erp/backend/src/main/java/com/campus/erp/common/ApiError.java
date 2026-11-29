package com.campus.erp.common;

import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.List;

public record ApiError(
    Instant timestamp,
    int status,
    String code,
    String message,
    String path,
    List<FieldError> details
) {
    public record FieldError(String field, String message) {}

    public static ApiError of(HttpStatus status, String code, String message, String path, List<FieldError> details) {
        return new ApiError(Instant.now(), status.value(), code, message, path, details);
    }
}
