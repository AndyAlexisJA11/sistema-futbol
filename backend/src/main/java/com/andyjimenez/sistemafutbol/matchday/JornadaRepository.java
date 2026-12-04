package com.andyjimenez.sistemafutbol.matchday;

import com.andyjimenez.sistemafutbol.match.FasePartido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JornadaRepository extends JpaRepository<Jornada, Long> {

    boolean existsByTorneo_IdTorneoAndNumero(Long idTorneo, Integer numero);

    boolean existsByTorneo_IdTorneoAndFase(
            Long idTorneo,
            FasePartido fase
    );
}
