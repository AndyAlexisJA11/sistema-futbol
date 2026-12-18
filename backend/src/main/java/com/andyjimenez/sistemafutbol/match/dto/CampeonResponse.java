package com.andyjimenez.sistemafutbol.match.dto;

public class CampeonResponse {

    private Long idEquipo;
    private String nombreEquipo;

    public CampeonResponse(Long idEquipo, String nombreEquipo) {
        this.idEquipo = idEquipo;
        this.nombreEquipo = nombreEquipo;
    }

    public Long getIdEquipo() {
        return idEquipo;
    }

    public String getNombreEquipo() {
        return nombreEquipo;
    }
}
