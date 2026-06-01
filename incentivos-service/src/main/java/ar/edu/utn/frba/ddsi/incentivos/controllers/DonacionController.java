package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.NotificacionDonacionDTO;
import ar.edu.utn.frba.ddsi.incentivos.services.DonacionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/novedades/donaciones")
public class DonacionController {
  private final DonacionService service;

  public DonacionController(DonacionService service) {
    this.service = service;
  }

  @PostMapping
  public void recibirNotificacion(@RequestBody NotificacionDonacionDTO request) {
    this.service.recibirNotificacion(request);
  }
}
