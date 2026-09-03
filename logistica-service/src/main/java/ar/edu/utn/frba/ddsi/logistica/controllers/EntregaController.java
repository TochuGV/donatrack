package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dto.entrega.CambioEstadoEntregaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.logistica.services.EntregaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/entregas")
public class EntregaController {
  private final EntregaService service;

  public EntregaController(EntregaService service) {
    this.service = service;
  }

  @GetMapping
  public List<EntregaResponse> getAll() {
    return this.service.getAll();
  }

  @GetMapping("/{id}")
  public EntregaResponse getById(@PathVariable String id) {
    return this.service.getById(id);
  }

  @PatchMapping("/{id}")
  public EntregaResponse update(@PathVariable String id, @Valid @RequestBody CambioEstadoEntregaRequest request) {
    return this.service.cambiarEstadoEntrega(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable String id) {
    this.service.delete(id);
  }
}
