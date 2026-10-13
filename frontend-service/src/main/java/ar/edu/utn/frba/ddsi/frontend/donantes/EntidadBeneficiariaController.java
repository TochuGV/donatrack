package ar.edu.utn.frba.ddsi.frontend.donantes;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.EntidadBeneficiariaService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('DONANTE')")
public class EntidadBeneficiariaController {

  private final EntidadBeneficiariaService entidadBeneficiariaService;

  @GetMapping("/donantes/entidades")
  public String listarEntidades(
      @RequestParam(required = false) String razonSocial,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "1") int size,
      Model model) {

    PageResponse<EntidadBeneficiariaResponse> paginaEntidades =
        entidadBeneficiariaService.findAll(razonSocial, page, size);

    model.addAttribute("pagina", paginaEntidades);
    model.addAttribute("entidades", paginaEntidades.content());
    model.addAttribute("razonSocial", razonSocial);

    return "donantes/entidades";
  }
}
