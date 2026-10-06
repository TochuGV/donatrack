package ar.edu.utn.frba.ddsi.frontend.common.controllers;

import ar.edu.utn.frba.ddsi.frontend.donaciones.dto.donacion.CambioEstadoDonacionRequest;
import ar.edu.utn.frba.ddsi.frontend.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.donaciones.dto.donacion.FiltrosDonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.donaciones.dto.donacion.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.donaciones.services.CategoriaService;
import ar.edu.utn.frba.ddsi.frontend.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.frontend.donaciones.services.SubcategoriaService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class EntidadBeneficiariaDashboardController {
  private static final String VISTA_DASHBOARD = "entidades-beneficiarias/dashboard";

  private final CategoriaService categoriaService;
  private final SubcategoriaService subcategoriaService;
  private final DonacionService donacionService;

  @GetMapping({"/entidades-beneficiarias/dashboard", "/views/entidad-beneficiaria/dashboard.html"})
  String mostrarDashboard(
      @RequestParam(required = false) Long categoriaId,
      @RequestParam(required = false) Long subcategoriaId,
      Model model) {
    var categorias = categoriaService.findAll();
    Long categoriaSeleccionada = categorias.stream()
        .anyMatch(categoria -> categoriaId != null && categoriaId.equals(categoria.id()))
        ? categoriaId
        : null;
    List<SubcategoriaResponse> subcategorias = categoriaSeleccionada == null
        ? List.of()
        : subcategoriaService.findAllByCategoriaId(categoriaSeleccionada);
    boolean subcategoriaValida = subcategoriaId != null
        && subcategorias.stream().anyMatch(subcategoria -> subcategoriaId.equals(subcategoria.id()));
    Long subcategoriaSeleccionada = subcategoriaValida ? subcategoriaId : null;
    List<DonacionResponse> donaciones = donacionService.findAllFiltered(new FiltrosDonacionDTO(
        null, null, null, subcategoriaValida ? subcategoriaSeleccionada : null, null, null, null, null));

    model.addAttribute("categorias", categorias);
    model.addAttribute("subcategorias", subcategorias);
    model.addAttribute("categoriaId", categoriaSeleccionada);
    model.addAttribute("subcategoriaId", subcategoriaSeleccionada);
    model.addAttribute("donaciones", donaciones);
    return VISTA_DASHBOARD;
  }

  @PostMapping("/entidades-beneficiarias/donaciones/{id}/entregada")
  ResponseEntity<Map<String, String>> confirmarEntrega(@PathVariable Long id) {
    try {
      donacionService.update(id, new CambioEstadoDonacionRequest(
          "ENTREGADA", "Recepción confirmada por la entidad beneficiaria"));
      return ResponseEntity.ok(Map.of("mensaje", "La recepción fue confirmada."));
    } catch (WebClientResponseException ex) {
      String mensaje = ex.getStatusCode().value() == HttpStatus.BAD_GATEWAY.value()
          ? "El servicio de incentivos no respondió. Compruebe el estado de la donación antes de reintentar."
          : "No se pudo actualizar el estado de la donación.";
      return ResponseEntity.status(ex.getStatusCode()).body(Map.of("mensaje", mensaje));
    } catch (WebClientRequestException ex) {
      return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
          .body(Map.of("mensaje", "No se pudo conectar con el backend. Intente nuevamente más tarde."));
    }
  }
}
