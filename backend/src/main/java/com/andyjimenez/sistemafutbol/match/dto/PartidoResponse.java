package com.andyjimenez.sistemafutbol.match.dto;

import com.andyjimenez.sistemafutbol.match.EstadoPartido;
import com.andyjimenez.sistemafutbol.match.FasePartido;
import com.andyjimenez.sistemafutbol.match.TipoEncuentro;

import java.time.LocalDateTime;

public class PartidoResponse {
    private Long idPartido;
    private Long idJornada;
    private Long idEquipoLocal;
    private Long idEquipoVisitante;
    private LocalDateTime fechaHora;
    private EstadoPartido estado;
    private FasePartido fase;
    private TipoEncuentro tipoEncuentro;
    private Integer numeroLlave;
    private Integer golesLocal;
    private Integer golesVisitante;
    private Boolean definidoPorPenales;
    private Long idEquipoGanadorPenales;
    private Boolean reporteCerrado;

    public PartidoResponse(Long idPartido, Long idJornada,
                           Long idEquipoLocal, Long idEquipoVisitante,
                           LocalDateTime fechaHora, EstadoPartido estado,
                           FasePartido fase,
                           TipoEncuentro tipoEncuentro,
                           Integer numeroLlave,
                           Integer golesLocal,
                           Integer golesVisitante,
                           Boolean definidoPorPenales,
                           Long idEquipoGanadorPenales,
                           Boolean reporteCerrado) {
        this.idPartido = idPartido;
        this.idJornada = idJornada;
        this.idEquipoLocal = idEquipoLocal;
        this.idEquipoVisitante = idEquipoVisitante;
        this.fechaHora = fechaHora;
        this.estado = estado;
        this.fase = fase;
        this.tipoEncuentro = tipoEncuentro;
        this.numeroLlave = numeroLlave;
        this.golesLocal = golesLocal;
        this.golesVisitante = golesVisitante;
        this.definidoPorPenales = definidoPorPenales;
        this.idEquipoGanadorPenales = idEquipoGanadorPenales;
        this.reporteCerrado = reporteCerrado;
    }

    public Long getIdPartido() {
        return idPartido;
    }

    public Long getIdJornada() {
        return idJornada;
    }

    public Long getIdEquipoVisitante() {
        return idEquipoVisitante;
    }

    public Long getIdEquipoLocal() {
        return idEquipoLocal;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public EstadoPartido getEstado() {
        return estado;
    }

    public FasePartido getFase() {
        return fase;
    }

    public TipoEncuentro getTipoEncuentro() {
        return tipoEncuentro;
    }

    public Integer getNumeroLlave() {
        return numeroLlave;
    }

    public Integer getGolesLocal() {
        return golesLocal;
    }

    public Integer getGolesVisitante() {
        return golesVisitante;
    }

    public Boolean getDefinidoPorPenales() {
        return definidoPorPenales;
    }

    public Long getIdEquipoGanadorPenales() {
        return idEquipoGanadorPenales;
    }

    public Boolean getReporteCerrado() {
        return reporteCerrado;
    }
}
