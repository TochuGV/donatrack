package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.NecesidadService;
import java.util.List;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/necesidades")
public class NecesidadController {
  private final NecesidadService service;

  public NecesidadController(NecesidadService necesidadService) {
    this.service = necesidadService;
  }

  @GetMapping
  public List<NecesidadResponseDTO> getAll() {
    return this.service.findAll();
  }

  @GetMapping("/{id}")
  public NecesidadResponseDTO getById(@PathVariable Long id) {
    return this.service.findById(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public NecesidadResponseDTO create(@RequestBody NecesidadCreateRequestDTO request) {
    return this.service.create(request);
  }

  @PutMapping("/{id}")
  public NecesidadResponseDTO update(@PathVariable Long id, @RequestBody NecesidadUpdateRequestDTO request) {
    return this.service.update(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    this.service.delete(id);
  }
}
