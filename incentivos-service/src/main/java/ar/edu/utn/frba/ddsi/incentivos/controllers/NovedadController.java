package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.NovedadDonacionesDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.ReferenciaExternaDTO;
import ar.edu.utn.frba.ddsi.incentivos.services.DonacionService;
import ar.edu.utn.frba.ddsi.incentivos.services.DonanteService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/novedades")
public class NovedadController {
  private final DonanteService donanteService;
  private final DonacionService donacionService;

  public NovedadController(DonanteService donanteService, DonacionService donacionService) {
    this.donanteService = donanteService;
    this.donacionService = donacionService;
  }

  @PostMapping("/donaciones") // recibirNuevaDonacion
  public void recibirNovedad(@RequestBody NovedadDonacionesDTO request) {
    this.donacionService.recibirNovedad(request);
  }

  @PostMapping("/donantes")
  public void recibirNuevoDonante(@RequestBody ReferenciaExternaDTO request){
    this.donanteService.recibirNuevoDonante(request);
  }
}
