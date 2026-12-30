package com.andyjimenez.sistemafutbol.exception;

import com.andyjimenez.sistemafutbol.exception.dto.ErrorResponse;
import com.andyjimenez.sistemafutbol.gol.LimiteGolesPartidoException;
import com.andyjimenez.sistemafutbol.match.FaseFinalNoDisponibleException;
import com.andyjimenez.sistemafutbol.match.ProgramacionPartidoException;
import com.andyjimenez.sistemafutbol.player.JugadorDuplicadoException;
import com.andyjimenez.sistemafutbol.player.JugadorNoEncontradoException;
import com.andyjimenez.sistemafutbol.player.JugadorNoPerteneceEquipoException;
import com.andyjimenez.sistemafutbol.registration.*;
import com.andyjimenez.sistemafutbol.team.EquipoDuplicadoException;
import com.andyjimenez.sistemafutbol.team.EquipoNoEncontradoException;
import com.andyjimenez.sistemafutbol.tournament.EstadoTorneoInvalidoException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FaseFinalNoDisponibleException.class)
    public ResponseEntity<ErrorResponse> manejarFaseFinalNoDisponible(
            FaseFinalNoDisponibleException ex,
            HttpServletRequest request) {

        return construirRespuestaError(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(ProgramacionPartidoException.class)
    public ResponseEntity<ErrorResponse> manejarProgramacionPartido(
            ProgramacionPartidoException ex,
            HttpServletRequest request) {

        return construirRespuestaError(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(LimiteGolesPartidoException.class)
    public ResponseEntity<ErrorResponse> manejarLimiteGolesPartido(
            LimiteGolesPartidoException ex,
            HttpServletRequest request) {

        return construirRespuestaError(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(InscripcionFueraDePlazoException.class)
    public ResponseEntity<ErrorResponse> manejarInscripcionFueraDePlazo(
            InscripcionFueraDePlazoException ex,
            HttpServletRequest request) {

        return construirRespuestaError(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(EstadoTorneoInvalidoException.class)
    public ResponseEntity<ErrorResponse> manejarEstadoTorneoInvalido(
            EstadoTorneoInvalidoException ex,
            HttpServletRequest request) {

        return construirRespuestaError(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(LimiteJugadoresException.class)
    public ResponseEntity<ErrorResponse> manejarLimiteJugadores(
            LimiteJugadoresException ex,
            HttpServletRequest request) {

        return construirRespuestaError(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(InscripcionDuplicadaException.class)
    public ResponseEntity<ErrorResponse> manejarInscripcionDuplicada(
            InscripcionDuplicadaException ex,
            HttpServletRequest request) {

        return construirRespuestaError(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(EquipoNoParticipaEnTorneoException.class)
    public ResponseEntity<ErrorResponse> manejarEquipoNoParticipaEnTorneo(
            EquipoNoParticipaEnTorneoException ex,
            HttpServletRequest request) {

        return construirRespuestaError(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(EstadoInscripcionInvalidoException.class)
    public ResponseEntity<ErrorResponse> manejarEstadoInscripcionInvalido(
            EstadoInscripcionInvalidoException ex,
            HttpServletRequest request) {

        return construirRespuestaError(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(InscripcionNoEncontradaException.class)
    public ResponseEntity<ErrorResponse> manejarInscripcionNoEncontrada(
            InscripcionNoEncontradaException ex,
            HttpServletRequest request) {

        return construirRespuestaError(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request
        );
    }


    private ResponseEntity<ErrorResponse> construirRespuestaError(
            HttpStatus status,
            String mensaje,
            HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                mensaje,
                request.getRequestURI()
        );

        return ResponseEntity
                .status(status)
                .body(error);
    }

    @ExceptionHandler(EquipoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> manejarEquipoNoEncontrado(
            EquipoNoEncontradoException ex,
            HttpServletRequest request) {

        return construirRespuestaError(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(EquipoDuplicadoException.class)
    public ResponseEntity<ErrorResponse> manejarEquipoDuplicado(
            EquipoDuplicadoException ex,
            HttpServletRequest request) {

        return construirRespuestaError(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(JugadorNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> manejarJugadorNoEncontrado(
            JugadorNoEncontradoException ex,
            HttpServletRequest request) {

        return construirRespuestaError(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(JugadorDuplicadoException.class)
    public ResponseEntity<ErrorResponse> manejarJugadorDuplicado(
            JugadorDuplicadoException ex,
            HttpServletRequest request) {

        return construirRespuestaError(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(JugadorNoPerteneceEquipoException.class)
    public ResponseEntity<ErrorResponse> manejarJugadorNoPerteneceEquipo(
            JugadorNoPerteneceEquipoException ex,
            HttpServletRequest request) {

        return construirRespuestaError(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request
        );
    }

}
