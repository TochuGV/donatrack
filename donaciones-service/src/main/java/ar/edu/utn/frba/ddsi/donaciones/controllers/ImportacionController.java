package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ImportacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.ImportacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/importaciones")
@PreAuthorize("hasRole('ADMIN') or hasAuthority('IMPORTAR_DONANTES')")
public class ImportacionController {
  private final ImportacionService service;

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @ResponseStatus(HttpStatus.ACCEPTED)
  public ImportacionResponse importar(@RequestParam("archivo") MultipartFile archivo) {
    return this.service.importar(archivo);
  }

  @GetMapping
  public List<ImportacionResponse> findAll() {
    return this.service.findAll();
  }
}
