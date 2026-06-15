package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CandidatosAsignacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.PuntajeNecesidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.AsignacionService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/asignaciones")
public class AsignacionController {

  private final AsignacionService asignacionService;

  public AsignacionController(AsignacionService asignacionService) {
    this.asignacionService = asignacionService;
  }

  // El Administrador consulta los rankings generados a la madrugada
  @GetMapping("/rankings")
  public List<CandidatosAsignacionResponse> obtenerRankingsDelDia() {
    return this.asignacionService.obtenerRankingsDelDia();
  }

  @GetMapping("/rankings/{id}")
  public PuntajeNecesidadDTO obtenerPuestoPorAlgoritmo (@PathVariable Long id, @RequestParam String algoritmoOrigen, @RequestParam Integer puesto) {
    return this.asignacionService.obtenerPuestoCandidatoPorDonacion(id, algoritmoOrigen, puesto);
  }

  @PostMapping("/rankings")
  public void generarRankingsDelDia() {
    this.asignacionService.cargarRankings();
  }

  // El Administrador elige una necesidad del ranking y confirma la asignación
  @PostMapping
  public void confirmarAsignacion(@RequestParam Long idDonacion, @RequestParam Long idNecesidadElegida) {
    this.asignacionService.confirmarAsignacion(idDonacion, idNecesidadElegida);
  }
}