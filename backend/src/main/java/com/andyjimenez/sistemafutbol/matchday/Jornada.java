package com.andyjimenez.sistemafutbol.matchday;

import com.andyjimenez.sistemafutbol.match.FasePartido;
import com.andyjimenez.sistemafutbol.tournament.Torneo;
import jakarta.persistence.*;

@Entity
@Table(name = "jornada")
public class Jornada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_jornada")
    private Long idJornada;

    @Column(name = "numero", nullable = false)
    private Integer numero;

    @Enumerated(EnumType.STRING)
    @Column(name = "fase", nullable = false, length = 20)
    private FasePartido fase;

    @ManyToOne
    @JoinColumn(name = "id_torneo", nullable = false)
    private Torneo torneo;

    public Jornada(){}

    public Long getIdJornada() {
        return idJornada;
    }

    public void setIdJornada(Long idJornada) {
        this.idJornada = idJornada;
    }

    public Integer getNumero() {
        return numero;
    }

    public void setNumero(Integer numero) {
        this.numero = numero;
    }

    public FasePartido getFase() {
        return fase;
    }

    public void setFase(FasePartido fase) {
        this.fase = fase;
    }

    public Torneo getTorneo() {
        return torneo;
    }

    public void setTorneo(Torneo torneo) {
        this.torneo = torneo;
    }
}
