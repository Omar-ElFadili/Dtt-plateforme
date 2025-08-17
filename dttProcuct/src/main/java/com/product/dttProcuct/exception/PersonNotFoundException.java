package com.product.dttProcuct.exception;


public class PersonNotFoundException extends Exception {
    private static final long serialVersionUID = 1L;

    public PersonNotFoundException(String message) {
        super(message);
    }

    public PersonNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}