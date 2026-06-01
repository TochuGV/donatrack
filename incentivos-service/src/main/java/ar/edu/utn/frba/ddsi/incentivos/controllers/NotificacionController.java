package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.NotificacionDonacionDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.ReferenciaExternaDTO;
import ar.edu.utn.frba.ddsi.incentivos.services.DonacionService;
import ar.edu.utn.frba.ddsi.incentivos.services.DonanteService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/novedades")
public class NotificacionController {
  private final DonanteService donanteService;
  private final DonacionService donacionService;

  public NotificacionController(DonanteService donanteService, DonacionService donacionService) {
    this.donanteService = donanteService;
    this.donacionService = donacionService;
  }

  @PostMapping("/donaciones") // recibirNuevaDonacion
  public void recibirNotificacion(@RequestBody NotificacionDonacionDTO request) {
    this.donacionService.recibirNotificacion(request);
  }

  @PostMapping("/donantes")
  public void recibirNuevoDonante(@RequestBody ReferenciaExternaDTO request){
    this.donanteService.recibirNuevoDonante(request);
  }
}
