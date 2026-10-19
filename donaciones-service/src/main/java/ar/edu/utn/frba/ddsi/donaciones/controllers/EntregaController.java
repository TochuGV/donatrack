package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.EntregaService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/entregas")
public class EntregaController {
  private final EntregaService entregaService;

  @PreAuthorize("hasRole('ADMIN') or (hasAnyAuthority('SERV_VER_ENTREGAS'))")
  @GetMapping
  public List<EntregaResponse> obtenerDonacionesDelDia() {
    return entregaService.obtenerEntregasDelDia();
  }
}
