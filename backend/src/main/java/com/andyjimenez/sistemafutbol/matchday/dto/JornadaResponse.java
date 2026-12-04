package com.andyjimenez.sistemafutbol.matchday.dto;

import com.andyjimenez.sistemafutbol.match.FasePartido;

public class JornadaResponse {

    private Long idJornada;
    private Integer numero;
    private FasePartido fase;
    private Long idTorneo;

    public JornadaResponse(
            Long idJornada,
            Integer numero,
            FasePartido fase,
            Long idTorneo
    ) {
        this.idJornada = idJornada;
        this.numero = numero;
        this.fase = fase;
        this.idTorneo = idTorneo;
    }

    public Long getIdJornada() {
        return idJornada;
    }

    public Integer getNumero() {
        return numero;
    }

    public FasePartido getFasePartido() {
        return fase;
    }

    public Long getIdTorneo() {
        return idTorneo;
    }
}
