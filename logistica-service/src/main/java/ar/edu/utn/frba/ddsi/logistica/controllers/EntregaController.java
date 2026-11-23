package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.CambioEstadoEntregaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.logistica.services.EntregaService;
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
@RequestMapping("/entregas")
public class EntregaController {
  private final EntregaService entregaService;

  @GetMapping
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('VER_VIAJES') or hasAuthority('VER_ENTREGAS')")
  public List<EntregaResponse> getAll(
    @RequestParam(name = "entidadId", required = false) Long entidadId,
    @RequestParam(name = "estado", required = false) String estado
  ) {
    return this.entregaService.getAll(entidadId, estado);
  }

  @GetMapping("/paginadas")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('VER_VIAJES') or hasAuthority('VER_ENTREGAS')")
  public PageResponse<EntregaResponse> getAllPaginadas(
      @RequestParam(name = "entidadId", required = false) Long entidadId,
      @RequestParam(name = "estados", required = false) List<String> estados,
      @PageableDefault(size = 9) Pageable pageable
  ) {
    return PageResponse.from(this.entregaService.obtenerEntregasPaginadas(entidadId, estados, pageable));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or hasAnyAuthority('VER_VIAJES', 'VER_ENTREGAS')")
  public EntregaResponse getById(@PathVariable String id) {
    return this.entregaService.getById(id);
  }

  @PatchMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or hasAnyAuthority('CONFIRMAR_ENTREGA', 'VER_ENTREGAS')")
  public EntregaResponse update(@PathVariable String id, @Valid @RequestBody CambioEstadoEntregaRequest request) {
    return this.entregaService.cambiarEstadoEntrega(id, request);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('GESTIONAR_LOGISTICA')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable String id) {
    this.entregaService.delete(id);
  }
}
