package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.MetricasCamionesResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionUpdateRequest;
import ar.edu.utn.frba.ddsi.logistica.services.CamionService;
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
@PreAuthorize("hasRole('ADMIN') or hasAuthority('GESTIONAR_LOGISTICA')")
@RequestMapping("/camiones")
public class CamionController {
  private final CamionService camionService;

  @GetMapping
  public PageResponse<CamionResponse> getAll(
      @PageableDefault(size = 9) Pageable pageable
  ) {
    return PageResponse.from(this.camionService.getAll(pageable));
  }

  @GetMapping({"/metricas"})
  public MetricasCamionesResponse getMetricas() {
    return this.camionService.obtenerMetricas();
  }

  @GetMapping("/{id}")
  public CamionResponse getById(@PathVariable String id) {
    return this.camionService.getById(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public CamionResponse create(@Valid @RequestBody CamionRequest request) {
    return this.camionService.registrarCamion(request);
  }

  @PatchMapping("/{id}")
  public CamionResponse update(@PathVariable String id, @Valid @RequestBody CamionUpdateRequest request) {
    return this.camionService.actualizarChofer(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable String id) {
    this.camionService.delete(id);
  }
}
