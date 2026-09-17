package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dto.donante.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.services.DonanteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/donantes")
public class DonanteController {
  private final DonanteService donanteService;

  @GetMapping
  public List<DonanteResponseDTO> getAll() {
    return this.donanteService.findAll();
  }

  @GetMapping("/{id}/metricas")
  public MetricasDonanteResponseDTO getMetricas(@PathVariable Long id, @RequestParam TipoDonante tipoDonante) {
    return this.donanteService.findMetricas(id, tipoDonante);
  }

  @GetMapping("/{id}/misiones")
  public List<MisionCompletadaResponseDTO> getMisionesCompletadas(@PathVariable Long id, @RequestParam TipoDonante tipoDonante) {
    return this.donanteService.findMisionesCompletadas(id, tipoDonante);
  }

  @GetMapping("/{id}/insignias")
  public List<InsigniaResponseDTO> getInsignias(@PathVariable Long id, @RequestParam TipoDonante tipoDonante) {
    return this.donanteService.findInsignias(id, tipoDonante);
  }

  @PatchMapping("/{id}/insignias/{nroMision}")
  public void actualizarImagenInsignia(
      @PathVariable Long id,
      @RequestParam TipoDonante tipoDonante,
      @PathVariable Integer nroMision,
      @RequestBody ImagenDTO request) {
    this.donanteService.actualizarImagenMision(id, tipoDonante, nroMision, request);
  }
}
