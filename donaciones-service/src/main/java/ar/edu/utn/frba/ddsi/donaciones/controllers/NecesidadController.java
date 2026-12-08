package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.services.NecesidadService;

import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/necesidades")
public class NecesidadController {
  private final NecesidadService necesidadService;

  @GetMapping
  public PageResponse<NecesidadResponse> getAll(@PageableDefault(size = 9) Pageable pageable) {
    return PageResponse.from(this.necesidadService.findAll(pageable));
  }

  @GetMapping("/{id}")
  public NecesidadResponse getById(@PathVariable Long id) {
    return this.necesidadService.findById(id);
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('CREAR_NECESIDAD')")
  @ResponseStatus(HttpStatus.CREATED)
  public NecesidadResponse create(@Valid @RequestBody NecesidadCreateRequest request) {
    return this.necesidadService.create(request);
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('EDITAR_NECESIDAD', 'ADMINISTRAR_TODO')")
  public NecesidadResponse update(@PathVariable Long id, @Valid @RequestBody NecesidadUpdateRequest request) {
    return this.necesidadService.update(id, request);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("(hasRole('ENTIDAD_BENEFICIARIA') or hasRole('ADMIN')) and hasAuthority('ELIMINAR_NECESIDAD')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    this.necesidadService.delete(id);
  }

  @PostMapping("/evaluar-recurrentes")
  @PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA') or hasRole('ADMIN')")
  public Map<String, Integer> evaluarRecurrentesVencidas() {
    int renovadas = this.necesidadService.evaluacionDiariaNecesidadesVencidas();
    return Map.of("renovadas", renovadas);
  }
}
