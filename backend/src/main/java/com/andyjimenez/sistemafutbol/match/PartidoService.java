package com.andyjimenez.sistemafutbol.match;

import com.andyjimenez.sistemafutbol.correction.CorreccionResultado;
import com.andyjimenez.sistemafutbol.correction.CorreccionResultadoRepository;
import com.andyjimenez.sistemafutbol.correction.dto.CorreccionResultadoRequest;
import com.andyjimenez.sistemafutbol.match.dto.*;
import com.andyjimenez.sistemafutbol.matchday.Jornada;
import com.andyjimenez.sistemafutbol.matchday.JornadaRepository;
import com.andyjimenez.sistemafutbol.matchday.JornadaService;
import com.andyjimenez.sistemafutbol.participation.ParticipacionTorneoRepository;
import com.andyjimenez.sistemafutbol.sancion.SancionService;
import com.andyjimenez.sistemafutbol.standings.TablaPosicionesService;
import com.andyjimenez.sistemafutbol.standings.dto.PosicionResponse;
import com.andyjimenez.sistemafutbol.team.Equipo;
import com.andyjimenez.sistemafutbol.team.EquipoService;
import com.andyjimenez.sistemafutbol.tournament.Torneo;
import com.andyjimenez.sistemafutbol.tournament.TorneoService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class PartidoService {
    private final PartidoRepository partidoRepository;
    private final JornadaService jornadaService;
    private final EquipoService equipoService;
    private final ParticipacionTorneoRepository participacionTorneoRepository;
    private final CorreccionResultadoRepository correccionResultadoRepository;
    private final SancionService sancionService;
    private final TablaPosicionesService tablaPosicionesService;
    private final JornadaRepository jornadaRepository;
    private final TorneoService torneoService;


    public PartidoService(PartidoRepository partidoRepository,
                          JornadaService jornadaService,
                          EquipoService equipoService,
                          ParticipacionTorneoRepository participacionTorneoRepository,
                          CorreccionResultadoRepository correccionResultadoRepository,
                          SancionService sancionService,
                          TablaPosicionesService tablaPosicionesService,
                          JornadaRepository jornadaRepository,
                          TorneoService torneoService) {
        this.partidoRepository = partidoRepository;
        this.jornadaService = jornadaService;
        this.equipoService = equipoService;
        this.participacionTorneoRepository = participacionTorneoRepository;
        this.correccionResultadoRepository = correccionResultadoRepository;
        this.sancionService = sancionService;
        this.tablaPosicionesService = tablaPosicionesService;
        this.jornadaRepository = jornadaRepository;
        this.torneoService = torneoService;
    }

    public PartidoResponse guardar(PartidoRequest request){
        if (request.getIdEquipoLocal().equals(request.getIdEquipoVisitante())){
            throw new PartidoEquiposIgualesException();
        }

        Jornada jornada = jornadaService.buscarJornadaPorId(request.getIdJornada());

        Long idTorneo = jornada.getTorneo().getIdTorneo();

        if (!participacionTorneoRepository.existsByTorneo_IdTorneoAndEquipo_IdEquipo(idTorneo, request.getIdEquipoLocal())){
            throw new EquipoNoParticipaEnPartidoException(
                    request.getIdEquipoLocal(), idTorneo
            );
        }

        if (!participacionTorneoRepository.existsByTorneo_IdTorneoAndEquipo_IdEquipo(idTorneo, request.getIdEquipoVisitante())){
            throw new EquipoNoParticipaEnPartidoException(request.getIdEquipoVisitante(),idTorneo);
        }
        Equipo equipoLocal = equipoService.buscarEquipoPorId(request.getIdEquipoLocal());

        Equipo equipoVisitante = equipoService.buscarEquipoPorId(request.getIdEquipoVisitante());

        Partido partido = new Partido();

        partido.setJornada(jornada);
        partido.setEquipoLocal(equipoLocal);
        partido.setEquipoVisitante(equipoVisitante);
        partido.setFechaHora(request.getFechaHora());
        partido.setEstado(EstadoPartido.PROGRAMADO);
        partido.setFase(FasePartido.FASE_REGULAR);
        partido.setTipoEncuentro(TipoEncuentro.UNICO);
        partido.setGolesLocal(null);
        partido.setGolesVisitante(null);


        Partido partidoGuardado = partidoRepository.save(partido);

        return convertirAResponse(partidoGuardado);
    }

    private PartidoResponse convertirAResponse(Partido partido){
        return new PartidoResponse(
                partido.getIdPartido(),
                partido.getJornada().getIdJornada(),
                partido.getEquipoLocal().getIdEquipo(),
                partido.getEquipoVisitante().getIdEquipo(),
                partido.getFechaHora(),
                partido.getEstado(),
                partido.getFase(),
                partido.getTipoEncuentro(),
                partido.getNumeroLlave(),
                partido.getGolesLocal(),
                partido.getGolesVisitante(),
                partido.getDefinidoPorPenales(),
                partido.getEquipoGanadorPenales() != null
                        ? partido.getEquipoGanadorPenales().getIdEquipo()
                        : null);
    }

    public List<PartidoResponse> listarTodos(){
        return partidoRepository.findAll()
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    public Partido buscarPartidoPorId(Long id){
        return partidoRepository.findById(id).orElseThrow(() -> new PartidoNoEncontradoException(id));
    }

    public PartidoResponse buscarPorId(Long id){
        Partido partido = buscarPartidoPorId(id);
        return convertirAResponse(partido);
    }

    public PartidoResponse registrarResultado(Long id, RestultadoPartidoRequest request){
        Partido partido = buscarPartidoPorId(id);

        if (partido.getEstado() != EstadoPartido.PROGRAMADO){
            throw new EstadoPartidoInvalidoException(
                    "Solo se puede registar en un partido PROGRAMADO"
            );
        }

        partido.setGolesLocal(request.getGolesLocal());
        partido.setGolesVisitante(request.getGolesVisitante());
        partido.setEstado(EstadoPartido.JUGADO);

        Partido partidoActualizado = partidoRepository.save(partido);

        sancionService.procesarSancionesPorPartido(partidoActualizado);

        return convertirAResponse(partidoActualizado);
    }

    public PartidoResponse corregirResultado(Long id, CorreccionResultadoRequest resultadoRequest){
        Partido partido = buscarPartidoPorId(id);

        if (partido.getEstado() != EstadoPartido.JUGADO){
            throw new EstadoPartidoInvalidoException(
                    "Solo se puede corregir el resultado de un partido JUGADO"
            );
        }

        CorreccionResultado correccion = new CorreccionResultado();

        correccion.setPartido(partido);
        correccion.setGolesLocalAnterior(partido.getGolesLocal());
        correccion.setGolesVisitanteAnterior(partido.getGolesVisitante());
        correccion.setGolesLocalNuevo(resultadoRequest.getGolesLocal());
        correccion.setGolesVisitaneNuevo(resultadoRequest.getGolesVisitante());
        correccion.setMotivo(resultadoRequest.getMotivo());
        correccion.setFechaCorreccion(LocalDateTime.now());


        correccionResultadoRepository.save(correccion);

        partido.setGolesLocal(resultadoRequest.getGolesLocal());
        partido.setGolesVisitante(resultadoRequest.getGolesVisitante());

        Partido partidoActualizado = partidoRepository.save(partido);

        return convertirAResponse(partidoActualizado);
    }

    @Transactional
    public List<PartidoResponse> generarCuartos(Long idTorneo) {

        if (jornadaRepository.existsByTorneo_IdTorneoAndFase(
                idTorneo, FasePartido.CUARTOS)){
            throw new FaseFinalNoDisponibleException(
                    "Los cuartos de final ya fueron generados para este torneo"
            );
        }

        long partidosPendientes = partidoRepository
                .countByJornada_Torneo_IdTorneoAndFaseAndEstadoNot(
                        idTorneo,
                        FasePartido.FASE_REGULAR,
                        EstadoPartido.JUGADO
                );

        if (partidosPendientes > 0){
            throw new FaseFinalNoDisponibleException(
                    "No se pueden generar los cuartos mientras existan partidos pendientes de la fase regular"
            );
        }

        List<PosicionResponse> clasificados =
                tablaPosicionesService.obtenerClasificados(idTorneo);

        if (clasificados.size() < 8) {
            throw new FaseFinalNoDisponibleException(
                    "Se necesitan 8 equipos clasificados para generar los cuartos"
            );
        }

        Torneo torneo = torneoService.buscarTorneoPorId(idTorneo);

        int ultimaJornadaRegular = torneo.calcularCantidadJornadas();



        Jornada jornadaIda = new Jornada();
        jornadaIda.setNumero(ultimaJornadaRegular + 1);
        jornadaIda.setTorneo(torneo);
        jornadaIda.setFase(FasePartido.CUARTOS);

        Jornada jornadaVuelta = new Jornada();
        jornadaVuelta.setNumero(ultimaJornadaRegular + 2);
        jornadaVuelta.setTorneo(torneo);
        jornadaVuelta.setFase(FasePartido.CUARTOS);

        jornadaIda = jornadaRepository.save(jornadaIda);
        jornadaVuelta = jornadaRepository.save(jornadaVuelta);

        List<Partido> partidos = new ArrayList<>();

        for (int i = 0; i < 4; i++) {

            int numeroLlave = i + 1;

            PosicionResponse mejor = clasificados.get(i);
            PosicionResponse peor = clasificados.get(7 - i);

            Equipo equipoMejor =
                    equipoService.buscarEquipoPorId(mejor.getIdEquipo());

            Equipo equipoPeor =
                    equipoService.buscarEquipoPorId(peor.getIdEquipo());

            Partido ida = new Partido();
            ida.setJornada(jornadaIda);
            ida.setEquipoLocal(equipoPeor);
            ida.setEquipoVisitante(equipoMejor);
            ida.setEstado(EstadoPartido.PROGRAMADO);
            ida.setFase(FasePartido.CUARTOS);
            ida.setTipoEncuentro(TipoEncuentro.IDA);
            ida.setNumeroLlave(numeroLlave);

            Partido vuelta = new Partido();
            vuelta.setJornada(jornadaVuelta);
            vuelta.setEquipoLocal(equipoMejor);
            vuelta.setEquipoVisitante(equipoPeor);
            vuelta.setEstado(EstadoPartido.PROGRAMADO);
            vuelta.setFase(FasePartido.CUARTOS);
            vuelta.setTipoEncuentro(TipoEncuentro.VUELTA);
            vuelta.setNumeroLlave(numeroLlave);


            partidos.add(ida);
            partidos.add(vuelta);
        }

        return partidoRepository.saveAll(partidos)
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    public PartidoResponse programarPartido(
            Long idPartido,
            ProgramarPartidoRequest request) {

        Partido partido = buscarPartidoPorId(idPartido);

        if (partido.getEstado() == EstadoPartido.JUGADO){
            throw new ProgramacionPartidoException(
                    "No se puede modificar la programacion de un partido ya jugado"
            );

        }

        boolean conflictoLocal = partidoRepository.existeConflictoHorario(
                request.getFechaHora(),
                idPartido,
                partido.getEquipoLocal().getIdEquipo()
        );

        boolean conflictoVisitante = partidoRepository.existeConflictoHorario(
                request.getFechaHora(),
                idPartido,
                partido.getEquipoVisitante().getIdEquipo()
        );

        if (conflictoLocal || conflictoVisitante){
            throw new ProgramacionPartidoException(
                    "Uno de los equipos ya tiene un partido programado en esa fecha y hora"
            );
        }

        partido.setFechaHora(request.getFechaHora());


        Partido partidoActualizado = partidoRepository.save(partido);

        return convertirAResponse(partidoActualizado);


    }

    public LlaveResponse obtenerResultadoLlave(Long idTorneo,
                                               Integer numeroLlave) {

        List<Partido> partidos = partidoRepository
                .findByJornada_Torneo_IdTorneoAndFaseAndNumeroLlave(
                        idTorneo,
                        FasePartido.CUARTOS,
                        numeroLlave
                );

        if (partidos.size() != 2) {
            throw new FaseFinalNoDisponibleException(
                    "La llave no tiene los dos partidos requeridos"
            );
        }

        Partido ida = partidos.stream()
                .filter(p -> p.getTipoEncuentro() == TipoEncuentro.IDA)
                .findFirst()
                .orElseThrow(() -> new FaseFinalNoDisponibleException(
                        "No existe el partido de id"
                ));

        Partido vuelta = partidos.stream()
                .filter(p -> p.getTipoEncuentro() == TipoEncuentro.VUELTA)
                .findFirst()
                .orElseThrow(() -> new FaseFinalNoDisponibleException(
                        "No existe el partido de vuelta"
                ));

        if (ida.getEstado() != EstadoPartido.JUGADO || vuelta.getEstado() != EstadoPartido.JUGADO) {

            throw new FaseFinalNoDisponibleException(
                    "La llave todavia no ha finalizado"
            );
        }

        Equipo equipo1 = ida.getEquipoLocal();
        Equipo equipo2 = ida.getEquipoVisitante();

        int golesEquipo1 = ida.getGolesLocal() + vuelta.getGolesVisitante();
        int golesEquipo2 = ida.getGolesVisitante() + vuelta.getGolesLocal();



        Long idEquipoGanador = null;
        String nombreEquipoGanador = null;

        if (golesEquipo1 > golesEquipo2){
            idEquipoGanador = equipo1.getIdEquipo();
            nombreEquipoGanador = equipo1.getNombre();
        } else if (golesEquipo2 > golesEquipo1) {
            idEquipoGanador = equipo2.getIdEquipo();
            nombreEquipoGanador = equipo2.getNombre();
        }else {
            if (Boolean.TRUE.equals(vuelta.getDefinidoPorPenales()) && vuelta.getEquipoGanadorPenales() != null){
                idEquipoGanador = vuelta.getEquipoGanadorPenales().getIdEquipo();

                nombreEquipoGanador = vuelta.getEquipoGanadorPenales().getNombre();
            }
        }

        return new LlaveResponse(
                numeroLlave,
                equipo1.getIdEquipo(),
                equipo1.getNombre(),
                equipo2.getIdEquipo(),
                equipo2.getNombre(),
                golesEquipo1,
                golesEquipo2,
                idEquipoGanador,
                nombreEquipoGanador
                );
    }

    public PartidoResponse registrarGanadorPenales(Long idPartido,
                                                   GanadorPenalesRequest request){

        Partido partido = buscarPartidoPorId(idPartido);

        if (partido.getTipoEncuentro() != TipoEncuentro.VUELTA){
            throw new FaseFinalNoDisponibleException(
                    "El ganador por penales solo puede registrarse en el partido de vuelta"
            );
        }

        Equipo equipoGanador = equipoService.buscarEquipoPorId(request.getIdEquipoGanador());

        boolean perteneceAlPartido = partido.getEquipoLocal().getIdEquipo().equals(equipoGanador.getIdEquipo()) || partido.getEquipoVisitante().getIdEquipo()
                .equals(equipoGanador.getIdEquipo());

        if (!perteneceAlPartido){
            throw new FaseFinalNoDisponibleException(
                    "El equipo ganador por penales no pertenece a esta llave"
            );
        }

        if (partido.getEstado() != EstadoPartido.JUGADO){
            throw new FaseFinalNoDisponibleException(
                    "No se puede registrar un ganador por penales si el partido no ha sido jugado"
            );
        }

        LlaveResponse llave = obtenerResultadoLlave(
                partido.getJornada().getTorneo().getIdTorneo(),
                partido.getNumeroLlave()
        );

        if (!llave.getGolesEquipo1().equals(llave.getGolesEquipo2())){
            throw new FaseFinalNoDisponibleException(
                    "Solo se puede registrar ganador por penales si el marcador global esta empatado"
            );
        }

        partido.setDefinidoPorPenales(true);
        partido.setEquipoGanadorPenales(equipoGanador);

        Partido partidoActualizado = partidoRepository.save(partido);

        return convertirAResponse(partidoActualizado);


    }



}
