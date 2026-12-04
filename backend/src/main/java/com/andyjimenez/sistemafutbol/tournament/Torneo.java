package com.andyjimenez.sistemafutbol.tournament;

import com.andyjimenez.sistemafutbol.season.Temporada;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "torneo")
public class Torneo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTorneo;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "cantidad_equipos", nullable = false)
    private Integer cantidadEquipos;

    @Column(name = "cantidad_vueltas", nullable = false)
    private Integer cantidadVueltas;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoTorneo estado;

    @Column(name = "jornada_limite_inscripcion", nullable = false)
    private Integer jornadaLimiteInscripcion;

    @ManyToOne
    @JoinColumn(name = "id_temporada", nullable = false)
    private Temporada temporada;

    public Torneo() {
    }

    public Long getIdTorneo() {
        return idTorneo;
    }

    public void setIdTorneo(Long idTorneo) {
        this.idTorneo = idTorneo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Integer getCantidadEquipos() {
        return cantidadEquipos;
    }

    public void setCantidadEquipos(Integer cantidadEquipos) {
        this.cantidadEquipos = cantidadEquipos;
    }

    public Integer getCantidadVueltas() {
        return cantidadVueltas;
    }

    public void setCantidadVueltas(Integer cantidadVueltas) {
        this.cantidadVueltas = cantidadVueltas;
    }

    public EstadoTorneo getEstado() {
        return estado;
    }

    public void setEstado(EstadoTorneo estado) {
        this.estado = estado;
    }

    public Integer getJornadaLimiteInscripcion() {
        return jornadaLimiteInscripcion;
    }

    public void setJornadaLimiteInscripcion(Integer jornadaLimiteInscripcion) {
        this.jornadaLimiteInscripcion = jornadaLimiteInscripcion;
    }

    public Temporada getTemporada() {
        return temporada;
    }

    public void setTemporada(Temporada temporada) {
        this.temporada = temporada;
    }

    public int calcularCantidadJornadas(){

        int jornadasPorVuelta;

        if (cantidadEquipos % 2 == 0){
            jornadasPorVuelta = cantidadEquipos - 1;
        }else {
            jornadasPorVuelta = cantidadEquipos;
        }

        return jornadasPorVuelta * cantidadVueltas;
    }
}
