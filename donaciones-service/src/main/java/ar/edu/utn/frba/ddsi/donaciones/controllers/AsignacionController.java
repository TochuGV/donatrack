package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CandidatosAsignacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.AsignacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/asignaciones")
public class AsignacionController {
  private final AsignacionService asignacionService;

  @GetMapping("/rankings")
  public List<CandidatosAsignacionResponse> obtenerRankingsDelDia() {
    return this.asignacionService.obtenerRankingsDelDia();
  }

  @PostMapping("/rankings")
  public void generarRankingsDelDia() {
    this.asignacionService.cargarRankings();
  }

  @PostMapping
  public void confirmarAsignacion(@RequestParam Long idDonacion, @RequestParam Long idNecesidadElegida) {
    this.asignacionService.confirmarAsignacion(idDonacion, idNecesidadElegida);
  }
}