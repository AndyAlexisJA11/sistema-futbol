package com.andyjimenez.sistemafutbol.match.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class ProgramarPartidoRequest {

    @NotNull
    private LocalDateTime fechaHora;

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }
}
