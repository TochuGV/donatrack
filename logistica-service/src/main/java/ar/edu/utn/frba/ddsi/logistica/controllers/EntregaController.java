package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dto.entrega.CambioEstadoEntregaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.logistica.services.EntregaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/entregas")
public class EntregaController {
  private final EntregaService entregaService;


  @GetMapping
  public List<EntregaResponse> getAll(@RequestParam(name = "entidadId", required = false) Long entidadId,
                                      @RequestParam(name = "estado", required = false) String estado
                                      ) {
    return this.entregaService.getAll(entidadId, estado);
  }

  @GetMapping("/{id}")
  public EntregaResponse getById(@PathVariable String id) {
    return this.entregaService.getById(id);
  }

  @PatchMapping("/{id}")
  public EntregaResponse update(@PathVariable String id, @Valid @RequestBody CambioEstadoEntregaRequest request) {
    return this.entregaService.cambiarEstadoEntrega(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable String id) {
    this.entregaService.delete(id);
  }
}
