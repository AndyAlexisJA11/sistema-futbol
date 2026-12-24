package com.andyjimenez.sistemafutbol.registration;

import com.andyjimenez.sistemafutbol.match.EstadoPartido;
import com.andyjimenez.sistemafutbol.match.FasePartido;
import com.andyjimenez.sistemafutbol.match.Partido;
import com.andyjimenez.sistemafutbol.match.PartidoRepository;
import com.andyjimenez.sistemafutbol.participation.ParticipacionTorneo;
import com.andyjimenez.sistemafutbol.participation.ParticipacionTorneoRepository;
import com.andyjimenez.sistemafutbol.player.Jugador;
import com.andyjimenez.sistemafutbol.player.JugadorDuplicadoException;
import com.andyjimenez.sistemafutbol.player.JugadorService;
import com.andyjimenez.sistemafutbol.registration.dto.InscripcionRequest;
import com.andyjimenez.sistemafutbol.registration.dto.InscripcionResponse;
import com.andyjimenez.sistemafutbol.team.Equipo;
import com.andyjimenez.sistemafutbol.team.EquipoNoEncontradoException;
import com.andyjimenez.sistemafutbol.team.EquipoService;
import com.andyjimenez.sistemafutbol.tournament.EstadoTorneo;
import com.andyjimenez.sistemafutbol.tournament.EstadoTorneoInvalidoException;
import com.andyjimenez.sistemafutbol.tournament.Torneo;
import com.andyjimenez.sistemafutbol.tournament.TorneoService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class InscripcionService {

    private final InscripcionRepository inscripcionRepository;
    private final JugadorService jugadorService;
    private final EquipoService equipoService;
    private final TorneoService torneoService;
    private final ParticipacionTorneoRepository participacionTorneoRepository;
    private final PartidoRepository partidoRepository;

    public InscripcionService(InscripcionRepository inscripcionRepository,
                              JugadorService jugadorService,
                              EquipoService equipoService,
                              TorneoService torneoService,
                              ParticipacionTorneoRepository participacionTorneoRepository,
                              PartidoRepository partidoRepository) {
        this.inscripcionRepository = inscripcionRepository;
        this.jugadorService = jugadorService;
        this.equipoService = equipoService;
        this.torneoService = torneoService;
        this.participacionTorneoRepository = participacionTorneoRepository;
        this.partidoRepository = partidoRepository;
    }

    public InscripcionResponse guardar(InscripcionRequest request){

        if (inscripcionRepository.existsByJugador_IdJugadorAndTorneo_IdTorneoAndEstadoNot(request.getIdJugador(), request.getIdTorneo(), EstadoInscripcion.RECHAZADA)){
            throw new InscripcionDuplicadaException(request.getIdJugador(), request.getIdTorneo());
        }

        if (!participacionTorneoRepository.existsByTorneo_IdTorneoAndEquipo_IdEquipo(
                request.getIdTorneo(),
                request.getIdEquipo())){
            throw new EquipoNoParticipaEnTorneoException(
                    request.getIdEquipo(),
                    request.getIdTorneo()
            );
        }

        long cantidadJugadores = inscripcionRepository.countByEquipo_IdEquipoAndTorneo_IdTorneoAndEstadoNot(
                request.getIdEquipo(),
                request.getIdTorneo(),
                EstadoInscripcion.RECHAZADA
        );

        if (cantidadJugadores >= 24){
            throw new LimiteJugadoresException(
                    request.getIdEquipo(),
                    request.getIdTorneo()
            );
        }

        Jugador jugador = jugadorService.buscarJugadorPorId(request.getIdJugador());
        Equipo equipo = equipoService.buscarEquipoPorId(request.getIdEquipo());
        Torneo torneo = torneoService.buscarTorneoPorId(request.getIdTorneo());

        if (torneo.getEstado() == EstadoTorneo.FINALIZADO){
            throw new EstadoTorneoInvalidoException(
                    "No se permiten inscripciones en un torneo finalizado"
            );
        }

        Optional<Partido> ultimoPartidoJugado =
                partidoRepository.findTopByJornada_Torneo_IdTorneoAndFaseAndEstadoOrderByJornada_NumeroDesc(
                        torneo.getIdTorneo(),
                        FasePartido.FASE_REGULAR,
                        EstadoPartido.JUGADO
                );

        if (ultimoPartidoJugado.isPresent()){

            Integer jornadaActual =
                    ultimoPartidoJugado.get().getJornada().getNumero();

            if (jornadaActual > torneo.getJornadaLimiteInscripcion()){
                throw new InscripcionFueraDePlazoException(
                        jornadaActual,
                        torneo.getJornadaLimiteInscripcion()
                );
            }
        }


        Inscripcion inscripcion = new Inscripcion();

        inscripcion.setJugador(jugador);
        inscripcion.setEquipo(equipo);
        inscripcion.setTorneo(torneo);
        inscripcion.setEstado(EstadoInscripcion.BORRADOR);

        Inscripcion inscripcionGuardada = inscripcionRepository.save(inscripcion);

        return convertirAResponse(inscripcionGuardada);
    }

    private InscripcionResponse convertirAResponse(Inscripcion inscripcion){
        return new InscripcionResponse(
        inscripcion.getIdInscripcion(),
        inscripcion.getJugador().getIdJugador(),
        inscripcion.getEquipo().getIdEquipo(),
        inscripcion.getTorneo().getIdTorneo(),
        inscripcion.getEstado());
    }

    public List<InscripcionResponse> listarTodos(){
        return inscripcionRepository.findAll()
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    public Inscripcion buscarInscripcionPorId(Long id){
        return inscripcionRepository.findById(id)
                .orElseThrow(() -> new InscripcionNoEncontradaException(id));
    }

    public InscripcionResponse buscarPorId(Long id){
        Inscripcion inscripcionEncontrada = buscarInscripcionPorId(id);

        return convertirAResponse(inscripcionEncontrada);
    }

    public InscripcionResponse enviar(Long id){
        Inscripcion inscripcion = buscarInscripcionPorId(id);

        if (inscripcion.getEstado() != EstadoInscripcion.BORRADOR){
            throw new EstadoInscripcionInvalidoException(
                    "Solo se puede enviar una inscripcion en estado BORRADOR"
            );
        }

        inscripcion.setEstado(EstadoInscripcion.ENVIADA);

        Inscripcion inscripcionActualizada = inscripcionRepository.save(inscripcion);

        return convertirAResponse(inscripcionActualizada);
    }

    public InscripcionResponse aprobar(Long id){
        Inscripcion inscripcion = buscarInscripcionPorId(id);

        if (inscripcion.getEstado() != EstadoInscripcion.ENVIADA){
            throw new EstadoInscripcionInvalidoException(
                    "solo se puede aprobar una inscripcion en estado ENVIADA"
            );
        }

        inscripcion.setEstado(EstadoInscripcion.APROBADA);

        Inscripcion inscripcionActualizada = inscripcionRepository.save(inscripcion);

        return convertirAResponse(inscripcionActualizada);
    }

    public InscripcionResponse rechazar(Long id){
        Inscripcion inscripcion = buscarInscripcionPorId(id);

        if (inscripcion.getEstado() != EstadoInscripcion.ENVIADA){
            throw new EstadoInscripcionInvalidoException(
                    "Solo se puede rechazar una inscripcion en estado ENVIADA"
            );
        }

        inscripcion.setEstado(EstadoInscripcion.RECHAZADA);

        Inscripcion inscripcionActualizada = inscripcionRepository.save(inscripcion);

        return convertirAResponse(inscripcionActualizada);
    }




}
