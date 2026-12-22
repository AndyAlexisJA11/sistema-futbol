package com.andyjimenez.sistemafutbol.match;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PartidoRepository extends JpaRepository<Partido, Long> {

    List<Partido> findByJornada_Torneo_IdTorneoAndEstado(
            Long idTorneo,
            EstadoPartido estado
    );

    long countByJornada_Torneo_IdTorneoAndFaseAndEstadoNot(
            Long idTorneo,
            FasePartido fase,
            EstadoPartido estado
    );

    @Query("""
    SELECT COUNT(p) > 0
    FROM Partido p
    WHERE p.fechaHora = :fechaHora
      AND p.idPartido <> :idPartido
      AND (
            p.equipoLocal.idEquipo = :idEquipo
         OR p.equipoVisitante.idEquipo = :idEquipo
      )
""")
    boolean existeConflictoHorario(
            @Param("fechaHora") LocalDateTime fechaHora,
            @Param("idPartido") Long idPartido,
            @Param("idEquipo") Long idEquipo
    );

    List<Partido> findByJornada_Torneo_IdTorneoAndFaseAndNumeroLlave(
            Long idTorneo,
            FasePartido fase,
            Integer numeroLlave
    );

    List<Partido> findByJornada_Torneo_IdTorneoAndEstadoAndFase(
            Long idTorneo,
            EstadoPartido estado,
            FasePartido fase
    );

    List<Partido> findByJornada_Torneo_IdTorneoAndFase(
            Long idTorneo,
            FasePartido fase
    );


    Optional<Partido> findTopByJornada_Torneo_IdTorneoAndFaseAndEstadoOrderByJornada_NumeroDesc(
            Long idTorneo,
            FasePartido fase,
            EstadoPartido estado
    );


}
