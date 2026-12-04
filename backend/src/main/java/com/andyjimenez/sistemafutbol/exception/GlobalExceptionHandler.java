package com.andyjimenez.sistemafutbol.exception;

import com.andyjimenez.sistemafutbol.match.FaseFinalNoDisponibleException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FaseFinalNoDisponibleException.class)
    public ResponseEntity<String> manejarFaseFinalNoDisponible(
            FaseFinalNoDisponibleException ex) {

        System.out.println("Entro al global exception handler");

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }
}
