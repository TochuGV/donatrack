package ar.edu.utn.frba.ddsi.frontend.entidades;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.NecesidadService;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.enums.TipoDonante;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class NecesidadEntidadController {
  private final NecesidadService necesidadService;
  private final EntidadBeneficiariaService entidadBeneficiariaService;
  @GetMapping({"/entidades-beneficiarias/necesidades", "/views/entidad-beneficiaria/necesidades.html"})
  String listarNecesidades(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "1") int size,
      Model model) {
    Long idHardcodeado = 1L;

    PageResponse<NecesidadResponse> pagina = entidadBeneficiariaService.findNecesidadesById(idHardcodeado, page, size);

    model.addAttribute("pagina", pagina);
    model.addAttribute("necesidades", pagina.content());
    return "entidades-beneficiarias/necesidades";
  }
}
