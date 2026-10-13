package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ImportacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.ImportacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/importaciones")
@PreAuthorize("hasRole('ADMIN') or hasAuthority('IMPORTAR_DONANTES')")
public class ImportacionController {
  private final ImportacionService service;

  @PostMapping()
  public ImportacionResponse importar(@RequestBody String filePath) {
    return this.service.importar(filePath);
  }
}
