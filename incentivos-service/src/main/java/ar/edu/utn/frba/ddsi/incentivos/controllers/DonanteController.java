package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dto.donante.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.services.DonanteService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/donantes")
public class DonanteController {
  private final DonanteService service;

  public DonanteController(DonanteService donanteService) {
    this.service = donanteService;
  }

  @GetMapping
  public List<DonanteResponseDTO> getDonantes() {
    return this.service.getAll();
  }

  @GetMapping("/{id}/metricas")
  public MetricasDonanteResponseDTO getMetricas(@PathVariable Long id, @RequestParam TipoDonante tipoDonante) {
    return this.service.findMetricas(id, tipoDonante);
  }

  @GetMapping("/{id}/misiones")
  public List<MisionCompletadaResponseDTO> getMisionesCompletadas(@PathVariable Long id, @RequestParam TipoDonante tipoDonante) {
    return this.service.findMisionesCompletadas(id, tipoDonante);
  }

  @GetMapping("/{id}/insignias")
  public List<InsigniaResponseDTO> getInsignias(@PathVariable Long id, @RequestParam TipoDonante tipoDonante) {
    return this.service.findInsignias(id, tipoDonante);
  }

  @PatchMapping("/{id}/insignias/{nroMision}")
  public void actualizarImagenInsignia(
      @PathVariable Long id,
      @RequestParam TipoDonante tipoDonante,
      @PathVariable Integer nroMision,
      @RequestBody ImagenDTO request) {
    this.service.actualizarImagenMision(id, tipoDonante, nroMision, request);
  }
}
