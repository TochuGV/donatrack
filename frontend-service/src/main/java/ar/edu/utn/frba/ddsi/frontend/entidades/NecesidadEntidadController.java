package ar.edu.utn.frba.ddsi.frontend.entidades;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.FiltrosDonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.necesidad.NecesidadCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.CategoriaService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.NecesidadService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.SubcategoriaService;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.enums.TipoDonante;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
@RequiredArgsConstructor
public class NecesidadEntidadController {

  private final NecesidadService necesidadService;
  private final EntidadBeneficiariaService entidadBeneficiariaService;
  private final CategoriaService categoriaService;
  private final SubcategoriaService subcategoriaService; // Agregado

  private static final Long ENTIDAD_ID_MOCK = 1L;

  // 1. CARGA INICIAL COMPLETA DE LA PÁGINA
  @GetMapping({"/entidades-beneficiarias/necesidades", "/views/entidad-beneficiaria/necesidades.html"})
  public String listarNecesidades(
    @RequestParam(defaultValue = "0") Integer page,
    @RequestParam(defaultValue = "1") Integer size,
    Model model) {

    Long id = ENTIDAD_ID_MOCK;

    // A. Carga de datos para el Modal (Subcategorías arranca vacío)
    model.addAttribute("categorias", categoriaService.findAll());
    model.addAttribute("subcategorias", List.of());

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

  @GetMapping("/entidades-beneficiarias/dashboard/opciones-subcategoria")
  @ResponseBody // <- CLAVE: Evita que Thymeleaf intente renderizar una página completa
  public String opcionesSubcategoriaHTMX(@RequestParam(required = false) Long categoriaId) {

    // Si no hay categoría, devolvemos un option vacío
    if (categoriaId == null) {
      return "<option value=\"\">Seleccione una categoría primero</option>";
    }

    // Buscamos las subcategorías
    List<SubcategoriaResponse> subcategorias = subcategoriaService.findAllByCategoriaId(categoriaId);

    // Armamos el HTML manualmente (es ultra rápido y seguro)
    StringBuilder html = new StringBuilder("<option value=\"\">Seleccione una subcategoría...</option>");
    for (SubcategoriaResponse sub : subcategorias) {
      html.append("<option value=\"").append(sub.id()).append("\">")
        .append(sub.nombre())
        .append("</option>");
    }

    return html.toString();
  }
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

    return "entidades-beneficiarias/necesidades :: tabla-necesidades";
  }

  // 3. CREACIÓN DE NUEVA NECESIDAD (POST)
  @PostMapping("/entidades-beneficiarias/necesidades")
  public String crearNecesidad(
    @RequestParam Long subcategoriaId,
    @RequestParam Integer cantidadObjetivo,
    @RequestParam String descripcion,
    @RequestParam(required = false) String periodo,
    RedirectAttributes redirectAttributes) {

    try {
      String periodoSaneado = (periodo != null && !periodo.isBlank()) ? periodo : null;

      NecesidadCreateRequest request = new NecesidadCreateRequest(
        ENTIDAD_ID_MOCK,
        subcategoriaId,
        cantidadObjetivo,
        descripcion,
        periodoSaneado
      );

      necesidadService.create(request);

      redirectAttributes.addFlashAttribute("mensajeExito", "La necesidad fue registrada exitosamente.");

    } catch (Exception e) {
      redirectAttributes.addFlashAttribute("mensajeError", "Ocurrió un error al registrar la necesidad. Verifique los datos e intente nuevamente.");
    }

    return "redirect:/entidades-beneficiarias/necesidades";
  }
  @PostMapping("/entidades-beneficiarias/necesidades/eliminar")
  public String eliminarNecesidad(
    @RequestParam Long necesidadId,
    RedirectAttributes redirectAttributes) {

    try {
      // Llamada a tu servicio de frontend para borrar la necesidad
      necesidadService.delete(necesidadId);

      redirectAttributes.addFlashAttribute("mensajeExito", "La necesidad fue eliminada correctamente.");
    } catch (Exception e) {
      redirectAttributes.addFlashAttribute("mensajeError", "Error al intentar eliminar la necesidad.");
    }

    return "redirect:/entidades-beneficiarias/necesidades";
  }
}
