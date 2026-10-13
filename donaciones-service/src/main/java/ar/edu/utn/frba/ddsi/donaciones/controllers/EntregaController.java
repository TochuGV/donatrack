package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.entrega.EntregaResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import ar.edu.utn.frba.ddsi.donaciones.services.EntregaService;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/entregas")
@PreAuthorize("hasAnyAuthority('VER_ENTREGAS')")
public class EntregaController {
  private final EntregaService entregaService;

  @GetMapping
  public List<EntregaResponse> obtenerDonacionesDelDia() {
    return entregaService.obtenerEntregasDelDia();
  }
}
