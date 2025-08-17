package com.product.dttProcuct.exception;


public class ClientNotFound  extends Exception{
    public ClientNotFound(String message) {
        super(message);
    }

    public ClientNotFound(String message, Throwable cause) {
        super(message, cause);
    }
}