package ar.edu.utn.frba.ddsi.notificaciones.controllers;

import ar.edu.utn.frba.ddsi.notificaciones.dto.DestinatarioDTO;
import ar.edu.utn.frba.ddsi.notificaciones.dto.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.services.DestinatarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/destinatarios")
@PreAuthorize("hasRole('ADMIN')")
public class DestinatarioController {
  private final DestinatarioService service;

  @GetMapping("/{tipoDestinatario}/{id}")
  public DestinatarioDTO getById(
      @PathVariable TipoDestinatario tipoDestinatario,
      @PathVariable Long id) {
    return this.service.getById(tipoDestinatario, id);
  }

  @PatchMapping("/{tipoDestinatario}/{id}")
  public DestinatarioDTO update(
      @PathVariable TipoDestinatario tipoDestinatario,
      @PathVariable Long id,
      @Valid @RequestBody MedioContactoDTO request) {
    return this.service.update(tipoDestinatario, id, request);
  }
}
