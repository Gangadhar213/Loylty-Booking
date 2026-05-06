package com.loylty.booking.exception;

public class ApiException extends RuntimeException {

    public ApiException(String message) {
        super(message);
    }
}
