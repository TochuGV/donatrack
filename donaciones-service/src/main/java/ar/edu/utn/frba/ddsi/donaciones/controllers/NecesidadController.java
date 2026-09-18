package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.NecesidadService;
import java.util.List;

import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
@RequestMapping("/necesidades")
public class NecesidadController {
  private final NecesidadService necesidadService;

  @GetMapping
  public List<NecesidadResponseDTO> getAll() {
    return this.necesidadService.findAll();
  }

  @GetMapping("/{id}")
  public NecesidadResponseDTO getById(@PathVariable Long id) {
    return this.necesidadService.findById(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public NecesidadResponseDTO create(@RequestBody NecesidadCreateRequestDTO request) {
    return this.necesidadService.create(request);
  }

  @PutMapping("/{id}")
  public NecesidadResponseDTO update(@PathVariable Long id, @RequestBody NecesidadUpdateRequestDTO request) {
    return this.necesidadService.update(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    this.necesidadService.delete(id);
  }
}
