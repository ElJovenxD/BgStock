package com.bgstock.service.exception;

public class ConflictoConcurrenciaException extends RuntimeException {

    public ConflictoConcurrenciaException(String message) {
        super(message);
    }
}
