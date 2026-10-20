package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.NovedadDonacionesDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.ReferenciaExternaDTO;
import ar.edu.utn.frba.ddsi.incentivos.services.DonacionService;
import ar.edu.utn.frba.ddsi.incentivos.services.DonanteService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/novedades")
public class NovedadController {
  private final DonanteService donanteService;
  private final DonacionService donacionService;

  @PostMapping("/donantes")
  @PreAuthorize("hasAnyAuthority('SERV_ENVIAR_DONANTE')")
  public void recibirNuevoDonante(@RequestBody ReferenciaExternaDTO request){
    this.donanteService.recibirNuevoDonante(request);
  }

  @PostMapping("/donaciones") // recibirNuevaDonacion
  @PreAuthorize("hasAnyAuthority('SERV_ENVIAR_DONACIONES')")
  public void recibirNovedad(@RequestBody NovedadDonacionesDTO request) {
    this.donacionService.recibirNovedad(request);
  }
}
