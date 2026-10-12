package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.services.DonanteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/donantes")
public class DonanteController {
  private final DonanteService donanteService;

  @GetMapping
  public List<DonanteResponse> getAll() {
    return this.donanteService.findAll();
  }

  @GetMapping("/{id}/metricas")
  public MetricasDonanteResponse getMetricas(@PathVariable Long id, @RequestParam TipoDonante tipoDonante) {
    return this.donanteService.findMetricas(id, tipoDonante);
  }

  @GetMapping("/{id}/misiones")
  public PageResponse<MisionCompletadaResponse> getMisionesCompletadas(
      @PathVariable Long id,
      @RequestParam TipoDonante tipoDonante,
      @PageableDefault(size = 9) Pageable pageable) {
    return  PageResponse.from(this.donanteService.findMisionesCompletadas(id, tipoDonante, pageable));
  }

  @GetMapping("/{id}/insignias")
  public PageResponse<InsigniaResponse> getInsignias(
      @PathVariable Long id,
      @RequestParam TipoDonante tipoDonante,
      @PageableDefault(size = 9) Pageable pageable) {
    return PageResponse.from(this.donanteService.findInsignias(id, tipoDonante, pageable));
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
