package com.andyjimenez.sistemafutbol.match;

import com.andyjimenez.sistemafutbol.correction.dto.CorreccionResultadoRequest;
import com.andyjimenez.sistemafutbol.match.dto.*;
import com.andyjimenez.sistemafutbol.report.dto.ReaperturaReporteRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/partidos")
public class PartidoController {

    private final PartidoService partidoService;

    public PartidoController (PartidoService partidoService){
        this.partidoService = partidoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PartidoResponse guardar(@Valid @RequestBody PartidoRequest request){
        return partidoService.guardar(request);
    }

    @GetMapping
    public List<PartidoResponse> listarTodos(){
        return partidoService.listarTodos();
    }

    @GetMapping("/{id}")
    public PartidoResponse buscarPorId(@PathVariable Long id){
        return partidoService.buscarPorId(id);
    }

    @PutMapping("/{id}/resultado")
    public PartidoResponse registrarResultado(@PathVariable Long id, @Valid @RequestBody RestultadoPartidoRequest request){
        return partidoService.registrarResultado(id, request);
    }

    @PutMapping("/{id}/corregir-resultado")
    public PartidoResponse corregirResultado(@PathVariable Long id, @Valid @RequestBody CorreccionResultadoRequest request){
        return partidoService.corregirResultado(id, request);
    }

    @PostMapping("/torneos/{idTorneo}/cuartos")
    public List<PartidoResponse> generarCuartos(@PathVariable Long idTorneo){

        return partidoService.generarCuartos(idTorneo);
    }

    @PutMapping("/{idPartido}/programacion")
    public PartidoResponse programarPartido(
            @PathVariable Long idPartido,
            @Valid @RequestBody ProgramarPartidoRequest request
            ){

        return partidoService.programarPartido(idPartido, request);
    }

    @PutMapping("/{idPartido}/ganador-penales")
    public PartidoResponse registrarPenales(
            @PathVariable Long idPartido,
            @Valid @RequestBody GanadorPenalesRequest request
            ){

        return partidoService.registrarGanadorPenales(idPartido, request);
    }

    @GetMapping("/torneos/{idTorneo}/cuartos/{numeroLlave}")
    public LlaveResponse obtenerResultadoLlave(
            @PathVariable Long idTorneo,
            @PathVariable Integer numeroLlave
    ){

        return partidoService.obtenerResultadoLlave(idTorneo, FasePartido.CUARTOS, numeroLlave);
    }

    @PostMapping("/torneos/{idTorneo}/semifinales")
    public List<PartidoResponse> generarSemifinales(
            @PathVariable Long idTorneo){
        return partidoService.generarSemifinales(idTorneo);
    }

    @GetMapping("/torneos/{idTorneo}/semifinales/{numeroLlave}")
    public LlaveResponse obtenerResultadosSemifinal(@PathVariable Long idTorneo, @PathVariable Integer numeroLlave){
        return partidoService.obtenerResultadoLlave(
                idTorneo,
                FasePartido.SEMIFINAL,
                numeroLlave);
    }

    @PostMapping("/torneos/{idTorneo}/final")
    public PartidoResponse generarFinal(@PathVariable Long idTorneo){

        return partidoService.generarFinal(idTorneo);
    }

    @GetMapping("torneos/{idTorneo}/final")
    public PartidoResponse obtenerFinal(@PathVariable Long idTorneo){

        return partidoService.obtenerFinal(idTorneo);
    }

    @GetMapping("/torneos/{idTorneo}/campeon")
    public CampeonResponse obtenerCampeon(@PathVariable Long idTorneo){

        return partidoService.obtenerCampeon(idTorneo);
    }

    @PutMapping("/{idPartido}/cerrar-reporte")
    public PartidoResponse cerrarReporte(@PathVariable Long idPartido){

        return partidoService.cerrarReporte(idPartido);
    }

    @PutMapping("/{idPartido}/reabrir-reporte")
    public PartidoResponse reabrirReporte(@PathVariable Long idPartido, @Valid @RequestBody ReaperturaReporteRequest request){

        return partidoService.reabrirReporte(idPartido, request);
    }

}
