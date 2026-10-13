package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CandidatoEntidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CandidatosAsignacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.AsignacionService;
import jakarta.websocket.server.PathParam;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/asignaciones")
@PreAuthorize("hasRole('ADMIN') and hasAuthority('ASIGNAR_DONACION')")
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

  @GetMapping("/donaciones/{id}/candidatos")
  public List<CandidatoEntidadResponse> obtenerCandidatosParaDonacion(@PathVariable Long id) {
    return this.asignacionService.obtenerCandidatosParaDonacion(id);
  }

  @PatchMapping("/donaciones/{id}")
  public DonacionResponse confirmarAsignacion(@PathVariable Long id, @RequestParam Long idNecesidad) {
    return this.asignacionService.confirmarAsignacion(id, idNecesidad);
  }
}