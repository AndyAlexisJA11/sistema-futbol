package com.andyjimenez.sistemafutbol.match.dto;

import jakarta.validation.constraints.NotNull;

public class GanadorPenalesRequest {


    @NotNull
    private Long idEquipoGanador;

    public Long getIdEquipoGanador() {
        return idEquipoGanador;
    }

    public void setIdEquipoGanador(Long idEquipoGanador) {
        this.idEquipoGanador = idEquipoGanador;
    }
}
