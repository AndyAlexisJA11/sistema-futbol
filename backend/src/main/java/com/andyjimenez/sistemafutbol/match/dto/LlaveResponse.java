package com.andyjimenez.sistemafutbol.match.dto;

public class LlaveResponse {
    private Integer numeroLlave;
    private Long idEquipo1;
    private String nombreEquipo1;
    private Long idEquipo2;
    private String nombreEquipo2;
    private Integer golesEquipo1;
    private Integer golesEquipo2;
    private Long idEquipoGanador;
    private String nombreEquipoGanador;

    public LlaveResponse(Integer numeroLlave,
                         Long idEquipo1,
                         String nombreEquipo1,
                         Long idEquipo2,
                         String nombreEquipo2,
                         Integer golesEquipo1,
                         Integer golesEquipo2,
                         Long idEquipoGanador,
                         String nombreEquipoGanador) {
        this.numeroLlave = numeroLlave;
        this.idEquipo1 = idEquipo1;
        this.nombreEquipo1 = nombreEquipo1;
        this.idEquipo2 = idEquipo2;
        this.nombreEquipo2 = nombreEquipo2;
        this.golesEquipo1 = golesEquipo1;
        this.golesEquipo2 = golesEquipo2;
        this.idEquipoGanador = idEquipoGanador;
        this.nombreEquipoGanador = nombreEquipoGanador;
    }

    public Integer getNumeroLlave() {
        return numeroLlave;
    }

    public Long getIdEquipo1() {
        return idEquipo1;
    }

    public String getNombreEquipo1() {
        return nombreEquipo1;
    }

    public Long getIdEquipo2() {
        return idEquipo2;
    }

    public String getNombreEquipo2() {
        return nombreEquipo2;
    }

    public Integer getGolesEquipo1() {
        return golesEquipo1;
    }

    public Integer getGolesEquipo2() {
        return golesEquipo2;
    }

    public Long getIdEquipoGanador() {
        return idEquipoGanador;
    }

    public String getNombreEquipoGanador() {
        return nombreEquipoGanador;
    }
}
