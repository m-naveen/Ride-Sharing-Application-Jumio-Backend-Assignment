package com.jumio.rideshare.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when no available driver can be matched to a ride request.
 */
@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class NoDriverAvailableException extends RuntimeException {
    public NoDriverAvailableException(String message) {
        super(message);
    }
}
