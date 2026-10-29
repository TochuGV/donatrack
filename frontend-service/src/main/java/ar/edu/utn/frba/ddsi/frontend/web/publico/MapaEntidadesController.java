package ar.edu.utn.frba.ddsi.frontend.web.publico;

import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.frontend.web.publico.dto.DetalleEntregasMapaViewDTO;
import ar.edu.utn.frba.ddsi.frontend.web.publico.dto.EntidadMapaViewDTO;
import ar.edu.utn.frba.ddsi.frontend.web.publico.mappers.MapaEntidadesViewMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequiredArgsConstructor
public class MapaEntidadesController {

  private final EntidadBeneficiariaService entidadBeneficiariaService;
  private final MapaEntidadesViewMapper viewMapper;

  @GetMapping({"/mapa-entidades", "/views/mapa-entidades.html"})
  public String mostrarMapaEntidades() {
    return "mapa-entidades";
  }

  @GetMapping("/mapa-entidades/entidades")
  @ResponseBody
  public ResponseEntity<List<EntidadMapaViewDTO>> listarEntidadesParaMapa() {
    return ResponseEntity.ok(
        this.viewMapper.toEntidadViewDTOList(this.entidadBeneficiariaService.findAllResumen())
    );
  }

  @GetMapping("/mapa-entidades/{id}/entregas")
  @ResponseBody
  public ResponseEntity<DetalleEntregasMapaViewDTO> obtenerEntregasDeEntidad(
      @PathVariable Long id,
      @RequestParam(name = "limit", defaultValue = "5") int limit) {
    return ResponseEntity.ok(
        this.viewMapper.toDetalleEntregasViewDTO(
            this.entidadBeneficiariaService.findDonacionesRecibidasById(id, 0, limit)
        )
    );
  }
}
