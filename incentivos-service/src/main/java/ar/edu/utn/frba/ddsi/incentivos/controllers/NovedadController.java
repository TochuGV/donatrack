package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.NovedadDonacionesDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.ReferenciaExternaDTO;
import ar.edu.utn.frba.ddsi.incentivos.services.DonacionService;
import ar.edu.utn.frba.ddsi.incentivos.services.DonanteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/novedades")
public class NovedadController {
  private final DonanteService donanteService;
  private final DonacionService donacionService;

  @PostMapping("/donantes")
  public void recibirNuevoDonante(@RequestBody ReferenciaExternaDTO request){
    this.donanteService.recibirNuevoDonante(request);
  }

  @PostMapping("/donaciones") // recibirNuevaDonacion
  public void recibirNovedad(@RequestBody NovedadDonacionesDTO request) {
    this.donacionService.recibirNovedad(request);
  }
}
