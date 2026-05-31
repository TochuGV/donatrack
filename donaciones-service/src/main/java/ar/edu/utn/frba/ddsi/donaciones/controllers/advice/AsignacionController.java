package ar.edu.utn.frba.ddsi.donaciones.controllers.advice;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.CandidatosAsignacionDonacion;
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
  public List<CandidatosAsignacionDonacion> obtenerRankingsDelDia() {
    return asignacionService.obtenerRankingsDelDia();
  }

  // El Administrador elige una necesidad del ranking y confirma la asignación
  @PostMapping("/confirmar")
  public void confirmarAsignacion(
      @RequestParam Long idDonacion,
      @RequestParam Long idNecesidadElegida
  ) {
    asignacionService.confirmarAsignacionFinal(idDonacion, idNecesidadElegida);
  }
}