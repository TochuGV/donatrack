package ar.edu.utn.frba.ddsi.frontend.entidades;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.FiltrosDonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.NecesidadService;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.enums.TipoDonante;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA')")
public class NecesidadEntidadController {

  private final NecesidadService necesidadService;
  private final EntidadBeneficiariaService entidadBeneficiariaService;
  private static final Long ENTIDAD_ID_MOCK = 1L;

  // 1. CARGA INICIAL COMPLETA DE LA PÁGINA
  @PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA') and hasAnyAuthority('VER_NECESIDAD')")
  @GetMapping({"/entidades-beneficiarias/necesidades", "/views/entidad-beneficiaria/necesidades.html"})
  public String listarNecesidades(
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "1") Integer size, // Tamaño en 1 para forzar paginación de prueba
      Model model) {

    Long id = ENTIDAD_ID_MOCK;

    try {
      var necesidadesPage = entidadBeneficiariaService.findNecesidadesById(id, page, size);

      model.addAttribute("necesidades", necesidadesPage.content());
      model.addAttribute("currentNecesidadesPage", page);
      model.addAttribute("totalNecesidadesPages", necesidadesPage.totalPages());
      model.addAttribute("necesidadesSize", size);
      model.addAttribute("totalNecesidadesElements", necesidadesPage.totalElements());
    } catch (Exception e) {
      model.addAttribute("necesidades", List.of());
      model.addAttribute("currentNecesidadesPage", page);
      model.addAttribute("totalNecesidadesPages", 1);
      model.addAttribute("necesidadesSize", size);
      model.addAttribute("totalNecesidadesElements", 0);
    }

    return "entidades-beneficiarias/necesidades";
  }

  // 2. ENDPOINT HTMX EXCLUSIVO PARA LA TABLA
  @PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA') and hasAnyAuthority('VER_NECESIDAD')")
  @GetMapping("/entidades-beneficiarias/necesidades/fragmento-necesidades")
  public String paginarNecesidades(
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "1") Integer size,
      Model model) {

    Long id = ENTIDAD_ID_MOCK;

    try {
      var necesidadesPage = entidadBeneficiariaService.findNecesidadesById(id, page, size);

      model.addAttribute("necesidades", necesidadesPage.content());
      model.addAttribute("currentNecesidadesPage", page);
      model.addAttribute("totalNecesidadesPages", necesidadesPage.totalPages());
      model.addAttribute("necesidadesSize", size);
      model.addAttribute("totalNecesidadesElements", necesidadesPage.totalElements());

    } catch (Exception e) {
      model.addAttribute("necesidades", List.of());
      model.addAttribute("currentNecesidadesPage", page);
      model.addAttribute("totalNecesidadesPages", 1);
      model.addAttribute("necesidadesSize", size);
      model.addAttribute("totalNecesidadesElements", 0);
      model.addAttribute("errorNecesidades", "Error al cargar necesidades.");
    }

    // Retorna la ruta exacta a la vista y el nombre del fragmento
    return "entidades-beneficiarias/necesidades :: tabla-necesidades";
  }
}
