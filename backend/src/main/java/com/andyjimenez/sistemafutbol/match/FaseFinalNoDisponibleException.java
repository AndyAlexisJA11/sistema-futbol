package com.andyjimenez.sistemafutbol.match;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class FaseFinalNoDisponibleException extends RuntimeException {
    public FaseFinalNoDisponibleException(String message) {
        super(message);
    }
}
