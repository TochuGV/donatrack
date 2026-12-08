package ar.edu.utn.frba.ddsi.frontend.web.donantes.controllers;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.EntidadBeneficiariaService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Slf4j
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('DONANTE')")
public class EntidadBeneficiariaController {

  private final EntidadBeneficiariaService entidadBeneficiariaService;

  @GetMapping("/donantes/entidades")
  public String listarEntidades(
      @RequestParam(required = false) String razonSocial,
      @RequestParam(required = false) String q,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "9") int size,
      Model model) {

    String filtro = (razonSocial != null && !razonSocial.isBlank())
        ? razonSocial.trim()
        : (q != null && !q.isBlank() ? q.trim() : null);

    int paginaEfectiva = Math.max(0, page);
    int tamanoEfectivo = (size > 0 && size <= 100) ? size : 9;

    boolean entidadesDisponibles = true;
    PageResponse<EntidadBeneficiariaResponse> paginaEntidades = null;
    try {
      paginaEntidades = entidadBeneficiariaService.findAll(filtro, paginaEfectiva, tamanoEfectivo);
    } catch (RuntimeException ex) {
      log.warn("No se pudieron obtener entidades beneficiarias | mensaje={}", ex.getMessage());
      entidadesDisponibles = false;
    }

    List<EntidadBeneficiariaResponse> entidades =
        (paginaEntidades != null && paginaEntidades.content() != null)
            ? paginaEntidades.content()
            : List.of();

    model.addAttribute("entidadesDisponibles", entidadesDisponibles);
    model.addAttribute("pagina", paginaEntidades);
    model.addAttribute("entidades", entidades);
    model.addAttribute("razonSocial", filtro);

    return "donantes/entidades";
  }
}
