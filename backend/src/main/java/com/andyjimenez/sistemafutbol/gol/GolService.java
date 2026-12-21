package com.andyjimenez.sistemafutbol.gol;

import com.andyjimenez.sistemafutbol.gol.dto.GolRequest;
import com.andyjimenez.sistemafutbol.gol.dto.GolResponse;
import com.andyjimenez.sistemafutbol.match.*;
import com.andyjimenez.sistemafutbol.player.Jugador;
import com.andyjimenez.sistemafutbol.player.JugadorNoPerteneceEquipoException;
import com.andyjimenez.sistemafutbol.player.JugadorService;
import com.andyjimenez.sistemafutbol.registration.EstadoInscripcion;
import com.andyjimenez.sistemafutbol.registration.InscripcionRepository;
import com.andyjimenez.sistemafutbol.team.Equipo;
import com.andyjimenez.sistemafutbol.team.EquipoService;
import org.springframework.stereotype.Service;

@Service
public class GolService {

    private final GolRepository golRepository;
    private final PartidoService partidoService;
    private final JugadorService jugadorService;
    private final EquipoService equipoService;
    private final InscripcionRepository inscripcionRepository;

    public GolService(GolRepository golRepository,
                      PartidoService partidoService,
                      JugadorService jugadorService,
                      EquipoService equipoService,
                      InscripcionRepository inscripcionRepository) {
        this.golRepository = golRepository;
        this.partidoService = partidoService;
        this.jugadorService = jugadorService;
        this.equipoService = equipoService;
        this.inscripcionRepository = inscripcionRepository;
    }

    public GolResponse guardar(GolRequest request) {

        Partido partido = partidoService.buscarPartidoPorId(request.getIdPartido());

        if (partido.getEstado() != EstadoPartido.JUGADO){
            throw new EstadoPartidoInvalidoException(
                    "solo se pueden registrar goles en un partido JUGADO"
            );
        }

        if (Boolean.TRUE.equals(partido.getReporteCerrado())){
            throw new EstadoPartidoInvalidoException(
                    "No se pueden registrar goles porque el reporte ya esta cerrado"
            );
        }

        Jugador jugador = jugadorService.buscarJugadorPorId(request.getIdJugador());
        Equipo equipo = equipoService.buscarEquipoPorId(request.getIdEquipo());

        if (!partido.getEquipoLocal().getIdEquipo().equals(request.getIdEquipo()) && !partido.getEquipoVisitante().getIdEquipo().equals(request.getIdEquipo())) {
            throw new EquipoNoParticipaEnPartidoException(
                    request.getIdEquipo(),
                    partido.getJornada().getTorneo().getIdTorneo()
            );
        }

        Long idTorneo = partido.getJornada().getTorneo().getIdTorneo();

        boolean jugadorPerteneceEquipo =
                inscripcionRepository.existsByJugador_IdJugadorAndEquipo_IdEquipoAndTorneo_IdTorneoAndEstado(
                        request.getIdJugador(),
                        request.getIdEquipo(),
                        idTorneo,
                        EstadoInscripcion.APROBADA
                );

        if (!jugadorPerteneceEquipo){
            throw new JugadorNoPerteneceEquipoException(
                    request.getIdJugador(),
                    request.getIdEquipo()
            );
        }

        long golesRegistrados = golRepository
                .countByPartido_IdPartidoAndEquipo_IdEquipo(
                        partido.getIdPartido(),
                        equipo.getIdEquipo()
                );

        int golesPermitidos;

        if (partido.getEquipoLocal().getIdEquipo().equals(equipo.getIdEquipo())){
            golesPermitidos = partido.getGolesLocal();
        }else {
            golesPermitidos = partido.getGolesVisitante();
        }

        if (golesRegistrados >= golesPermitidos){
            throw new LimiteGolesPartidoException(
                    "No se pueden registrar mas goles para este equipo ya que alcanzo el marcador final"
            );
        }

        Gol gol = new Gol();

        gol.setPartido(partido);
        gol.setJugador(jugador);
        gol.setEquipo(equipo);

        Gol golGuardado = golRepository.save(gol);

        return convertirAResponse(golGuardado);
    }

    private GolResponse convertirAResponse(Gol gol){
        return new GolResponse(
                gol.getIdGol(),
                gol.getPartido().getIdPartido(),
                gol.getJugador().getIdJugador(),
                gol.getEquipo().getIdEquipo()
        );
    }

    public void eliminarGol(Long idGol) {

        Gol gol = golRepository.findById(idGol)
                .orElseThrow(() ->
                        new IllegalArgumentException("El gol no existe")
                );

        Partido partido = gol.getPartido();

        if (Boolean.TRUE.equals(partido.getReporteCerrado())) {
            throw new EstadoPartidoInvalidoException(
                    "No se puede eliminar un gol porque el reporte del partido está cerrado"
            );
        }

        golRepository.delete(gol);
    }

}

