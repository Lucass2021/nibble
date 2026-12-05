package com.lucasdias.nibble.exceptions;

public class TooManyLoginRequestsException extends RuntimeException {
    public TooManyLoginRequestsException() {
        super("Too many login requests, try again later");
    }
}
