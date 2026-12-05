package com.lucasdias.nibble.exceptions;

public class InvalidLoginException extends RuntimeException {
    public InvalidLoginException() {
        super("Invalid or expired login");
    }
}
