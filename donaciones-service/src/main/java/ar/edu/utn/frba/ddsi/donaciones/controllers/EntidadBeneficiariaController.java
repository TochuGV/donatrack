package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.NecesidadEntidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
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
@RequestMapping("/entidades-beneficiarias")
public class EntidadBeneficiariaController {
  private final EntidadBeneficiariaService service;

  public EntidadBeneficiariaController(EntidadBeneficiariaService entidadBeneficiariaService) {
    this.service = entidadBeneficiariaService;
  }

  @GetMapping
  public List<EntidadBeneficiariaResponseDTO> getAll() {
    return this.service.findAll();
  }

  @GetMapping("/{id}")
  public EntidadBeneficiariaResponseDTO getById(@PathVariable Long id) {
    return this.service.findById(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public EntidadBeneficiariaResponseDTO create(@RequestBody EntidadBeneficiariaCreateRequestDTO request) {
    return this.service.create(request);
  }

  @PutMapping("/{id}")
  public EntidadBeneficiariaResponseDTO update(@PathVariable Long id, @RequestBody EntidadBeneficiariaUpdateRequestDTO request) {
    return this.service.update(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    this.service.delete(id);
  }

  @GetMapping("/{id}/necesidades")
  public List<NecesidadEntidadResponseDTO> getNecesidadesByEntidad(@PathVariable Long id) {
    return this.service.findNecesidadesByEntidadId(id);
  }
}