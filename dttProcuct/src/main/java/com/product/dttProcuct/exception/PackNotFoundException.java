package com.product.dttProcuct.exception;


public class PackNotFoundException extends RuntimeException {
    public PackNotFoundException(String message) {
        super(message);
    }

    public PackNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public PackNotFoundException(Throwable cause) {
        super(cause);
    }

    public PackNotFoundException() {
        super("Pack not found");
    }
}