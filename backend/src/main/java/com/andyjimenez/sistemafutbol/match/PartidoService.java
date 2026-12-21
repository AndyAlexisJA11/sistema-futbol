package com.andyjimenez.sistemafutbol.match;

import com.andyjimenez.sistemafutbol.correction.CorreccionResultado;
import com.andyjimenez.sistemafutbol.correction.CorreccionResultadoRepository;
import com.andyjimenez.sistemafutbol.correction.dto.CorreccionResultadoRequest;
import com.andyjimenez.sistemafutbol.gol.GolRepository;
import com.andyjimenez.sistemafutbol.match.dto.*;
import com.andyjimenez.sistemafutbol.matchday.Jornada;
import com.andyjimenez.sistemafutbol.matchday.JornadaRepository;
import com.andyjimenez.sistemafutbol.matchday.JornadaService;
import com.andyjimenez.sistemafutbol.participation.ParticipacionTorneoRepository;
import com.andyjimenez.sistemafutbol.report.ReaperturaReporte;
import com.andyjimenez.sistemafutbol.report.ReaperturaReporteRepository;
import com.andyjimenez.sistemafutbol.report.dto.ReaperturaReporteRequest;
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
import java.util.Comparator;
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
    private final GolRepository golRepository;
    private final ReaperturaReporteRepository reaperturaReporteRepository;


    public PartidoService(PartidoRepository partidoRepository,
                          JornadaService jornadaService,
                          EquipoService equipoService,
                          ParticipacionTorneoRepository participacionTorneoRepository,
                          CorreccionResultadoRepository correccionResultadoRepository,
                          SancionService sancionService,
                          TablaPosicionesService tablaPosicionesService,
                          JornadaRepository jornadaRepository,
                          TorneoService torneoService,
                          GolRepository golRepository,
                          ReaperturaReporteRepository reaperturaReporteRepository) {
        this.partidoRepository = partidoRepository;
        this.jornadaService = jornadaService;
        this.equipoService = equipoService;
        this.participacionTorneoRepository = participacionTorneoRepository;
        this.correccionResultadoRepository = correccionResultadoRepository;
        this.sancionService = sancionService;
        this.tablaPosicionesService = tablaPosicionesService;
        this.jornadaRepository = jornadaRepository;
        this.torneoService = torneoService;
        this.golRepository = golRepository;
        this.reaperturaReporteRepository = reaperturaReporteRepository;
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
                        : null,
                partido.getReporteCerrado());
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

    public PartidoResponse corregirResultado(
            Long id,
            CorreccionResultadoRequest resultadoRequest) {

        Partido partido = buscarPartidoPorId(id);

        if (partido.getEstado() != EstadoPartido.JUGADO) {
            throw new EstadoPartidoInvalidoException(
                    "Solo se puede corregir el resultado de un partido JUGADO"
            );
        }

        if (Boolean.TRUE.equals(partido.getReporteCerrado())){
            throw new EstadoPartidoInvalidoException(
                    "No se puede corregir el resultado porque el reporte del partido ya esta cerrado"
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

        // Si es FINAL, basta revisar el resultado del partido único
        if (partido.getFase() == FasePartido.FINAL
                && !resultadoRequest.getGolesLocal()
                .equals(resultadoRequest.getGolesVisitante())) {

            partido.setDefinidoPorPenales(false);
            partido.setEquipoGanadorPenales(null);
        }

        Partido partidoActualizado = partidoRepository.save(partido);

        // Si es CUARTOS o SEMIFINAL, hay que revisar el marcador GLOBAL
        if (partido.getFase() == FasePartido.CUARTOS
                || partido.getFase() == FasePartido.SEMIFINAL) {

            List<Partido> partidosLlave =
                    partidoRepository
                            .findByJornada_Torneo_IdTorneoAndFaseAndNumeroLlave(
                                    partido.getJornada()
                                            .getTorneo()
                                            .getIdTorneo(),
                                    partido.getFase(),
                                    partido.getNumeroLlave()
                            );

            Partido ida = partidosLlave.stream()
                    .filter(p -> p.getTipoEncuentro() == TipoEncuentro.IDA)
                    .findFirst()
                    .orElse(null);

            Partido vuelta = partidosLlave.stream()
                    .filter(p -> p.getTipoEncuentro() == TipoEncuentro.VUELTA)
                    .findFirst()
                    .orElse(null);

            if (ida != null
                    && vuelta != null
                    && ida.getEstado() == EstadoPartido.JUGADO
                    && vuelta.getEstado() == EstadoPartido.JUGADO) {

                int golesEquipo1 =
                        ida.getGolesLocal()
                                + vuelta.getGolesVisitante();

                int golesEquipo2 =
                        ida.getGolesVisitante()
                                + vuelta.getGolesLocal();

                if (golesEquipo1 != golesEquipo2) {
                    vuelta.setDefinidoPorPenales(false);
                    vuelta.setEquipoGanadorPenales(null);

                    partidoRepository.save(vuelta);
                }
            }
        }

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
                                               FasePartido fase,
                                               Integer numeroLlave) {

        List<Partido> partidos = partidoRepository
                .findByJornada_Torneo_IdTorneoAndFaseAndNumeroLlave(
                        idTorneo,
                        fase,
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

        boolean esVueltaEliminatoria =
                partido.getTipoEncuentro() == TipoEncuentro.VUELTA;

        boolean esFinal =
                partido.getFase() == FasePartido.FINAL
                && partido.getTipoEncuentro() == TipoEncuentro.UNICO;

        if (!esVueltaEliminatoria && !esFinal){
            throw new FaseFinalNoDisponibleException(
                    "El ganador por penales solo puede registrarse en una vuelta elimanatoria o en la final"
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

       if (partido.getFase() == FasePartido.FINAL){

           if (!partido.getGolesLocal().equals(partido.getGolesVisitante())){
               throw new FaseFinalNoDisponibleException(
                       "Solo se puede registrar ganador por penales si la final termino empatada"
               );
           }
       }else {
           LlaveResponse llave = obtenerResultadoLlave(
                   partido.getJornada().getTorneo().getIdTorneo(),
                   partido.getFase(),
                   partido.getNumeroLlave()
           );

           if (!llave.getGolesEquipo1().equals(llave.getGolesEquipo2())){
               throw new FaseFinalNoDisponibleException(
                       "Solo se puede registrar ganador por penales si el marcador global esta empatado"
               );
           }
       }

        partido.setDefinidoPorPenales(true);
        partido.setEquipoGanadorPenales(equipoGanador);

        Partido partidoActualizado = partidoRepository.save(partido);

        return convertirAResponse(partidoActualizado);


    }

    @Transactional
    public List<PartidoResponse> generarSemifinales(Long idTorneo){

        if (jornadaRepository.existsByTorneo_IdTorneoAndFase(
                idTorneo,
                FasePartido.SEMIFINAL
        )){
            throw new FaseFinalNoDisponibleException(
                    "Las semifinales ya fueron generadas para este torneo"
            );
        }

        LlaveResponse llave1 = obtenerResultadoLlave(idTorneo, FasePartido.CUARTOS, 1);
        LlaveResponse llave2 = obtenerResultadoLlave(idTorneo, FasePartido.CUARTOS, 2);
        LlaveResponse llave3 = obtenerResultadoLlave(idTorneo, FasePartido.CUARTOS, 3);
        LlaveResponse llave4 = obtenerResultadoLlave(idTorneo, FasePartido.CUARTOS, 4);

        if (llave1.getIdEquipoGanador() == null
                || llave2.getIdEquipoGanador() == null
                || llave3.getIdEquipoGanador() == null
                || llave4.getIdEquipoGanador() == null) {
            throw new FaseFinalNoDisponibleException(
                    "Todas las llaves de cuartos deben tener un ganador antes de generar semifinales"
            );
        }

        List<Equipo> semifinalistas = new ArrayList<>();

        semifinalistas.add(
                equipoService.buscarEquipoPorId(llave1.getIdEquipoGanador())
        );

        semifinalistas.add(
                equipoService.buscarEquipoPorId(llave2.getIdEquipoGanador())
        );

        semifinalistas.add(
                equipoService.buscarEquipoPorId(llave3.getIdEquipoGanador())
        );

        semifinalistas.add(
                equipoService.buscarEquipoPorId(llave4.getIdEquipoGanador())
        );

        semifinalistas.sort(
                Comparator.comparingInt(
                        equipo -> tablaPosicionesService.obtenerPosicioEquipo(
                                idTorneo,
                                equipo.getIdEquipo()
                        )
                )
        );

        Equipo semifinal1Mejor = semifinalistas.get(0);
        Equipo semifinal1Peor = semifinalistas.get(3);

        Equipo semifinal2Mejor = semifinalistas.get(1);
        Equipo semifinal2Peor = semifinalistas.get(2);

        Torneo torneo = torneoService.buscarTorneoPorId(idTorneo);

        int ultimaJornadaRegular = torneo.calcularCantidadJornadas();

        Jornada jornadaIda = new Jornada();
        jornadaIda.setNumero(ultimaJornadaRegular + 3);
        jornadaIda.setTorneo(torneo);
        jornadaIda.setFase(FasePartido.SEMIFINAL);

        Jornada jornadaVuelta = new Jornada();
        jornadaVuelta.setNumero(ultimaJornadaRegular + 4);
        jornadaVuelta.setTorneo(torneo);
        jornadaVuelta.setFase(FasePartido.SEMIFINAL);

        jornadaIda = jornadaRepository.save(jornadaIda);
        jornadaVuelta = jornadaRepository.save(jornadaVuelta);

        List<Partido> partidos = new ArrayList<>();

        Partido semifinal1Ida = new Partido();

        semifinal1Ida.setJornada(jornadaIda);
        semifinal1Ida.setEquipoLocal(semifinal1Peor);
        semifinal1Ida.setEquipoVisitante(semifinal1Mejor);
        semifinal1Ida.setEstado(EstadoPartido.PROGRAMADO);
        semifinal1Ida.setFase(FasePartido.SEMIFINAL);
        semifinal1Ida.setTipoEncuentro(TipoEncuentro.IDA);
        semifinal1Ida.setNumeroLlave(1);

        Partido semifinal1Vuelta = new Partido();

        semifinal1Vuelta.setJornada(jornadaVuelta);
        semifinal1Vuelta.setEquipoLocal(semifinal1Mejor);
        semifinal1Vuelta.setEquipoVisitante(semifinal1Peor);
        semifinal1Vuelta.setEstado(EstadoPartido.PROGRAMADO);
        semifinal1Vuelta.setFase(FasePartido.SEMIFINAL);
        semifinal1Vuelta.setTipoEncuentro(TipoEncuentro.VUELTA);
        semifinal1Vuelta.setNumeroLlave(1);

        partidos.add(semifinal1Ida);
        partidos.add(semifinal1Vuelta);

        Partido semifinal2Ida = new Partido();

        semifinal2Ida.setJornada(jornadaIda);
        semifinal2Ida.setEquipoLocal(semifinal2Peor);
        semifinal2Ida.setEquipoVisitante(semifinal2Mejor);
        semifinal2Ida.setEstado(EstadoPartido.PROGRAMADO);
        semifinal2Ida.setFase(FasePartido.SEMIFINAL);
        semifinal2Ida.setTipoEncuentro(TipoEncuentro.IDA);
        semifinal2Ida.setNumeroLlave(2);

        Partido semifinal2Vuelta = new Partido();

        semifinal2Vuelta.setJornada(jornadaVuelta);
        semifinal2Vuelta.setEquipoLocal(semifinal2Mejor);
        semifinal2Vuelta.setEquipoVisitante(semifinal2Peor);
        semifinal2Vuelta.setEstado(EstadoPartido.PROGRAMADO);
        semifinal2Vuelta.setFase(FasePartido.SEMIFINAL);
        semifinal2Vuelta.setTipoEncuentro(TipoEncuentro.VUELTA);
        semifinal2Vuelta.setNumeroLlave(2);

        partidos.add(semifinal2Ida);
        partidos.add(semifinal2Vuelta);


        return partidoRepository.saveAll(partidos)
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    @Transactional
    public PartidoResponse generarFinal(Long idTorneo){

        if (jornadaRepository.existsByTorneo_IdTorneoAndFase(
                idTorneo,
                FasePartido.FINAL
        )){
            throw new FaseFinalNoDisponibleException(
                    "La final ya fue generada para este torneo"
            );
        }

        LlaveResponse semifinal1 = obtenerResultadoLlave(
                idTorneo,
                FasePartido.SEMIFINAL,
                1
        );

        LlaveResponse semifinal2 = obtenerResultadoLlave(
                idTorneo,
                FasePartido.SEMIFINAL,
                2
        );

        if (semifinal1.getIdEquipoGanador() == null || semifinal2.getIdEquipoGanador() == null) {

            throw new FaseFinalNoDisponibleException(
                    "Las dos semifinales deben tener un ganador antes de generar la final"
            );
        }

        Equipo finalista1 = equipoService.buscarEquipoPorId(
                semifinal1.getIdEquipoGanador()
        );

        Equipo finalista2 = equipoService.buscarEquipoPorId(
                semifinal2.getIdEquipoGanador()
        );

        Torneo torneo = torneoService.buscarTorneoPorId(idTorneo);

        int ultimaJornadaRegular = torneo.calcularCantidadJornadas();

        Jornada jornadaFinal = new Jornada();

        jornadaFinal.setNumero(ultimaJornadaRegular + 5);
        jornadaFinal.setTorneo(torneo);
        jornadaFinal.setFase(FasePartido.FINAL);

        jornadaFinal = jornadaRepository.save(jornadaFinal);

        Partido finalPartido = new Partido();

        finalPartido.setJornada(jornadaFinal);
        finalPartido.setEquipoLocal(finalista1);
        finalPartido.setEquipoVisitante(finalista2);
        finalPartido.setEstado(EstadoPartido.PROGRAMADO);
        finalPartido.setFase(FasePartido.FINAL);
        finalPartido.setTipoEncuentro(TipoEncuentro.UNICO);
        finalPartido.setNumeroLlave(1);

        Partido partidoGuardado = partidoRepository.save(finalPartido);

        return convertirAResponse(partidoGuardado);

    }

    public PartidoResponse obtenerFinal(Long idTorneo){

        List<Partido> partidos = partidoRepository
                .findByJornada_Torneo_IdTorneoAndFase(
                        idTorneo,
                        FasePartido.FINAL
                );

        if (partidos.size() != 1){
            throw new FaseFinalNoDisponibleException(
                    "No existe una final valdia para este torneo"
            );
        }
        return convertirAResponse(partidos.get(0));
    }

    public CampeonResponse obtenerCampeon(Long idTorneo){

        List<Partido> partidos = partidoRepository
                .findByJornada_Torneo_IdTorneoAndFase(
                        idTorneo,
                        FasePartido.FINAL
                );

        if (partidos.size() != 1){
            throw new FaseFinalNoDisponibleException(
                    "No existe una final valida para este torneo"
            );
        }

        Partido finalPartido = partidos.get(0);

        if (finalPartido.getEstado() != EstadoPartido.JUGADO){
            throw new FaseFinalNoDisponibleException(
                    "La final todavia no ha sido jugada"
            );
        }

        Equipo campeon;

        if (finalPartido.getGolesLocal() > finalPartido.getGolesVisitante()){

            campeon = finalPartido.getEquipoLocal();

        } else if (finalPartido.getGolesVisitante() > finalPartido.getGolesLocal()) {

            campeon = finalPartido.getEquipoVisitante();

        }else {
            if (!Boolean.TRUE.equals(finalPartido.getDefinidoPorPenales()) || finalPartido.getEquipoGanadorPenales() == null){

                throw new FaseFinalNoDisponibleException(
                        "La final termino empatada y todavia no se ha registrado el ganador en penales"
                );
            }

            campeon = finalPartido.getEquipoGanadorPenales();
        }

        return new  CampeonResponse(
                campeon.getIdEquipo(),
                campeon.getNombre()
        );
    }

    public PartidoResponse cerrarReporte(Long idPartido){

        Partido partido = buscarPartidoPorId(idPartido);

        if (partido.getEstado() != EstadoPartido.JUGADO){

            throw new EstadoPartidoInvalidoException(
                    "Solo se puede cerrar el reporte de un partido JUGADO"
            );
        }

        long golesResgistradosLocal = golRepository
                .countByPartido_IdPartidoAndEquipo_IdEquipo(
                        partido.getIdPartido(),
                        partido.getEquipoLocal().getIdEquipo()
                );

        long golesRegistradosVisitante = golRepository
                .countByPartido_IdPartidoAndEquipo_IdEquipo(
                        partido.getIdPartido(),
                        partido.getEquipoVisitante().getIdEquipo()
                );

        if (golesResgistradosLocal != partido.getGolesLocal() || golesRegistradosVisitante != partido.getGolesVisitante()){

            throw new FaseFinalNoDisponibleException(
                    "No se puede cerrar el reporte porque los goles registrados no coinciden cone l marcador final"
            );
        }

        partido.setReporteCerrado(true);

        Partido partidoActualizado = partidoRepository.save(partido);

        return convertirAResponse(partidoActualizado);
    }

    @Transactional
    public PartidoResponse reabrirReporte(Long idPartido, ReaperturaReporteRequest request){

        Partido partido = buscarPartidoPorId(idPartido);

        if (!Boolean.TRUE.equals(partido.getReporteCerrado())){
            throw new EstadoPartidoInvalidoException(
                    "El reporte del partido ya se encuentra abierto"
            );
        }

        ReaperturaReporte reapertura = new ReaperturaReporte();
        reapertura.setPartido(partido);
        reapertura.setMotivo(request.getMotivo());
        reapertura.setFechaReapertura(LocalDateTime.now());

        reaperturaReporteRepository.save(reapertura);

        partido.setReporteCerrado(false);

        Partido partidoActualizado = partidoRepository.save(partido);

        return convertirAResponse(partidoActualizado);
    }


}
