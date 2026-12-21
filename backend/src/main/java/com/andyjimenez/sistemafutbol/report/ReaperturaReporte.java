package com.andyjimenez.sistemafutbol.report;

import com.andyjimenez.sistemafutbol.match.Partido;
import jakarta.persistence.*;
import jakarta.servlet.http.Part;

import java.time.LocalDateTime;

@Entity
@Table(name = "reapertura_reporte")
public class ReaperturaReporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reapertura")
    private Long idReapertura;

    @ManyToOne
    @JoinColumn(name = "id_partido", nullable = false)
    private Partido partido;

    @Column(nullable = false, length = 255)
    private String motivo;

    @Column(name = "fecha_reapertura", nullable = false)
    private LocalDateTime fechaReapertura;

    public Long getIdReapertura() {
        return idReapertura;
    }

    public void setIdReapertura(Long idReapertura) {
        this.idReapertura = idReapertura;
    }

    public Partido getPartido() {
        return partido;
    }

    public void setPartido(Partido partido) {
        this.partido = partido;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public LocalDateTime getFechaReapertura() {
        return fechaReapertura;
    }

    public void setFechaReapertura(LocalDateTime fechaReapertura) {
        this.fechaReapertura = fechaReapertura;
    }
}
