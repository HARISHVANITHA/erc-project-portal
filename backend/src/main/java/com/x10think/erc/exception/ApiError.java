package com.x10think.erc.exception;

import java.time.Instant;
import java.util.List;

/**
 * Consistent error response shape for every API error (spec section 34).
 * The frontend maps this to a user-friendly toast/message instead of showing raw server errors.
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<String> details
) {
    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(Instant.now(), status, error, message, path, List.of());
    }

    public static ApiError of(int status, String error, String message, String path, List<String> details) {
        return new ApiError(Instant.now(), status, error, message, path, details);
    }
}
