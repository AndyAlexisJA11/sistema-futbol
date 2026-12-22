package com.andyjimenez.sistemafutbol.registration;

public class InscripcionFueraDePlazoException extends RuntimeException {
    public InscripcionFueraDePlazoException(Integer jornadaActucal, Integer jornadaLimite) {
        super("Ya no se permiten incripciones. " +
                "La jornada limite era la " + jornadaLimite +
                " y actualmente el torneo ya paso a la jornada " + jornadaActucal);
    }
}
