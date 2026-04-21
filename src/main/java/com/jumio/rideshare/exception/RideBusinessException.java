package com.jumio.rideshare.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a business rule is violated (e.g., invalid status transition,
 * duplicate registration, paying for an unfinished ride).
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class RideBusinessException extends RuntimeException {
    public RideBusinessException(String message) {
        super(message);
    }
}
