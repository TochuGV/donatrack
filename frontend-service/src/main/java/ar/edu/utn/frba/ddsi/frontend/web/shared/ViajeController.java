package ar.edu.utn.frba.ddsi.frontend.web.shared;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.viaje.ViajeResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.services.ViajeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller("commonViajeController")
@ResponseBody
@RequestMapping("/api/mapa-viajes")
@RequiredArgsConstructor
public class ViajeController {
  private final ViajeService viajeService;

  @GetMapping
  public PageResponse<ViajeResponse> getViajesActivos(
      @RequestParam(required = false) Long entidadId,
      @RequestParam(required = false) Long humanoId,
      @RequestParam(required = false) Long juridicaId,
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "50") Integer size
  ) {
    return viajeService.findAll(true, entidadId, humanoId, juridicaId, page, size);
  }
}

