package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionUpdateRequest;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.services.CamionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/camiones")
public class CamionController {
  private final CamionService service;

  public CamionController(CamionService service) {
    this.service = service;
  }

  @GetMapping
  public List<CamionResponse> getAll() {
    return this.service.getAll();
  }

  @GetMapping("/{id}")
  public CamionResponse getById(@PathVariable Long id) {
    return this.service.getById(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public CamionResponse create(@Valid @RequestBody CamionRequest request) {
    return this.service.registrarCamion(request);
  }

  @PatchMapping("/{id}")
  public CamionResponse update(@PathVariable Long id, @Valid @RequestBody CamionUpdateRequest request) {
    return this.service.cambiarChofer(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    this.service.delete(id);
  }

}
