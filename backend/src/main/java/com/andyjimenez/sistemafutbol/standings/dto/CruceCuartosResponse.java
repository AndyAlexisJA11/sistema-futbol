package com.andyjimenez.sistemafutbol.standings.dto;

public class CruceCuartosResponse {
    private Integer posicionLocal;
    private Long idEquipoLocal;
    private String nombreEquipoLocal;

    private Integer posicionVisitante;
    private Long idEquipoVisitante;
    private String nombreEquipoVisitante;

    public CruceCuartosResponse(Integer posicionLocal, Long idEquipoLocal, String nombreEquipoLocal, Integer posicionVisitante, Long idEquipoVisitante, String nombreEquipoVisitante) {
        this.posicionLocal = posicionLocal;
        this.idEquipoLocal = idEquipoLocal;
        this.nombreEquipoLocal = nombreEquipoLocal;
        this.posicionVisitante = posicionVisitante;
        this.idEquipoVisitante = idEquipoVisitante;
        this.nombreEquipoVisitante = nombreEquipoVisitante;
    }

    public Integer getPosicionLocal() {
        return posicionLocal;
    }

    public Long getIdEquipoLocal() {
        return idEquipoLocal;
    }

    public String getNombreEquipoLocal() {
        return nombreEquipoLocal;
    }

    public Integer getPosicionVisitante() {
        return posicionVisitante;
    }

    public Long getIdEquipoVisitante() {
        return idEquipoVisitante;
    }

    public String getNombreEquipoVisitante() {
        return nombreEquipoVisitante;
    }
}
