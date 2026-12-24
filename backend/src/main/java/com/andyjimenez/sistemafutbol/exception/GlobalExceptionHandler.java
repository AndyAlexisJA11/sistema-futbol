package com.andyjimenez.sistemafutbol.exception;

import com.andyjimenez.sistemafutbol.gol.LimiteGolesPartidoException;
import com.andyjimenez.sistemafutbol.match.FaseFinalNoDisponibleException;
import com.andyjimenez.sistemafutbol.match.ProgramacionPartidoException;
import com.andyjimenez.sistemafutbol.registration.InscripcionFueraDePlazoException;
import com.andyjimenez.sistemafutbol.tournament.EstadoTorneoInvalidoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FaseFinalNoDisponibleException.class)
    public ResponseEntity<String> manejarFaseFinalNoDisponible(
            FaseFinalNoDisponibleException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    @ExceptionHandler(ProgramacionPartidoException.class)
    public ResponseEntity<String> manejarProgramacionPartido(
            ProgramacionPartidoException ex){

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    @ExceptionHandler(LimiteGolesPartidoException.class)
    public ResponseEntity<String> manejarLimiteGolesPartido(
            LimiteGolesPartidoException ex
    ){
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    @ExceptionHandler(InscripcionFueraDePlazoException.class)
    public ResponseEntity<String> manejarInscripcionFueraDePlazo(
            InscripcionFueraDePlazoException ex) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    @ExceptionHandler(EstadoTorneoInvalidoException.class)
    public ResponseEntity<String> manejarEstadoTorneoInvalido(
            EstadoTorneoInvalidoException ex
    ){
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

}
