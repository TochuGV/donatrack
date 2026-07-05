package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.EntregaService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/entregas")
public class EntregasController {
  private final EntregaService service;

  public EntregasController(EntregaService service) {
    this.service = service;
  }
  @GetMapping
  public List<EntregaResponse> obtenerDonacionesDelDia() {
    return service.obtenerEntregasDelDia();
  }
}
