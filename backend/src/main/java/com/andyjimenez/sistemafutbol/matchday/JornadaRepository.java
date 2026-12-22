package com.andyjimenez.sistemafutbol.matchday;

import com.andyjimenez.sistemafutbol.match.FasePartido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JornadaRepository extends JpaRepository<Jornada, Long> {

    boolean existsByTorneo_IdTorneoAndNumero(Long idTorneo, Integer numero);

    boolean existsByTorneo_IdTorneoAndFase(
            Long idTorneo,
            FasePartido fase
    );

    Optional<Jornada> findTopByTorneo_IdTorneoAndFaseOrderByNumeroDesc(
            Long idTorneo,
            FasePartido fase
    );
}
