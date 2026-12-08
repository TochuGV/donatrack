package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.services.DonanteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/donantes")
public class DonanteController {
  private final DonanteService donanteService;

  @GetMapping
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('GESTIONAR_DONANTES')")
  public List<DonanteResponse> getAll() {
    return this.donanteService.findAll();
  }

  @GetMapping("/{id}/metricas")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('VER_INCENTIVOS')")
  public MetricasDonanteResponse getMetricas(@PathVariable Long id, @RequestParam TipoDonante tipoDonante) {
    return this.donanteService.findMetricas(id, tipoDonante);
  }

  @GetMapping("/{id}/misiones")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('VER_INCENTIVOS')")
  public PageResponse<MisionCompletadaResponse> getMisionesCompletadas(
      @PathVariable Long id,
      @RequestParam TipoDonante tipoDonante,
      @PageableDefault(size = 9) Pageable pageable) {
    return  PageResponse.from(this.donanteService.findMisionesCompletadas(id, tipoDonante, pageable));
  }

  @GetMapping("/{id}/insignias")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('VER_INCENTIVOS')")
  public PageResponse<InsigniaResponse> getInsignias(
      @PathVariable Long id,
      @RequestParam TipoDonante tipoDonante,
      @PageableDefault(size = 9) Pageable pageable) {
    return PageResponse.from(this.donanteService.findInsignias(id, tipoDonante, pageable));
  }

  @PatchMapping("/{id}/insignias/{nroMision}")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('EDITAR_PERFIL')")
  public void actualizarImagenInsignia(
      @PathVariable Long id,
      @RequestParam TipoDonante tipoDonante,
      @PathVariable Integer nroMision,
      @Valid @RequestBody ImagenDTO request) {
    this.donanteService.actualizarImagenMision(id, tipoDonante, nroMision, request);
  }

  @GetMapping("/{id}/misiones/{nroMision}/publicacion")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('VER_INCENTIVOS') or hasAuthority('EDITAR_PERFIL')")
  public RegistroPublicacionResponse getPublicacionMision(
      @PathVariable Long id,
      @RequestParam TipoDonante tipoDonante,
      @PathVariable Integer nroMision) {
    return this.donanteService.obtenerPublicacionMision(id, tipoDonante, nroMision);
  }

  @PostMapping("/{id}/misiones/{nroMision}/publicacion")
  @ResponseStatus(HttpStatus.CREATED)
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('EDITAR_PERFIL')")
  public RegistroPublicacionResponse registrarPublicacionMision(
      @PathVariable Long id,
      @RequestParam TipoDonante tipoDonante,
      @PathVariable Integer nroMision,
      @Valid @RequestBody RegistroPublicacionRequest request) {
    return this.donanteService.registrarPublicacionMision(id, tipoDonante, nroMision, request);
  }
}
