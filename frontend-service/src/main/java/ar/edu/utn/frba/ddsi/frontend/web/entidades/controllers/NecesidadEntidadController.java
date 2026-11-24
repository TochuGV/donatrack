package ar.edu.utn.frba.ddsi.frontend.web.entidades.controllers;

import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import ar.edu.utn.frba.ddsi.common.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.necesidad.NecesidadCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.CategoriaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.NecesidadService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.SubcategoriaService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.HtmlUtils;

@Controller
@Slf4j
@RequiredArgsConstructor
public class NecesidadEntidadController {

  private static final int DEFAULT_SIZE_NECESIDADES = 10;

  private final NecesidadService necesidadService;
  private final EntidadBeneficiariaService entidadBeneficiariaService;
  private final CategoriaService categoriaService;
  private final SubcategoriaService subcategoriaService; // Agregado

  private static final Long ENTIDAD_ID_MOCK = 1L;

  // 1. CARGA INICIAL COMPLETA DE LA PÁGINA
  @GetMapping({"/entidades-beneficiarias/necesidades", "/views/entidad-beneficiaria/necesidades.html"})
  public String listarNecesidades(
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "10") Integer size,
      @SessionAttribute("userId") Long userId,
      Model model) {

    int paginaEfectiva = page != null ? Math.max(0, page) : 0;
    int tamanoEfectivo = (size != null && size > 0 && size <= 100) ? size : DEFAULT_SIZE_NECESIDADES;

    boolean necesidadesDisponibles = true;
    try {
      Long id = entidadBeneficiariaService.findByUserId(userId).id();

      // A. Carga de datos para el Modal (si vuelve de un error con categoría elegida, precarga sus subcategorías)
      model.addAttribute("categorias", categoriaService.findAll());
      Long prevCategoriaId = (Long) model.asMap().get("prevCategoriaId");
      model.addAttribute("subcategorias",
          prevCategoriaId != null ? subcategoriaService.findAllByCategoriaId(prevCategoriaId) : List.of());

      var necesidadesPage = entidadBeneficiariaService.findNecesidadesById(id, paginaEfectiva, tamanoEfectivo);

      model.addAttribute("necesidades", necesidadesPage.content());
      model.addAttribute("currentNecesidadesPage", paginaEfectiva);
      model.addAttribute("totalNecesidadesPages", necesidadesPage.totalPages());
      model.addAttribute("necesidadesSize", tamanoEfectivo);
      model.addAttribute("totalNecesidadesElements", necesidadesPage.totalElements());
    } catch (RuntimeException e) {
      log.warn("Sección de necesidades no disponible | userId={} mensaje={}", userId, e.getMessage());
      necesidadesDisponibles = false;
      model.addAttribute("categorias", List.of());
      model.addAttribute("subcategorias", List.of());
      model.addAttribute("necesidades", List.of());
      model.addAttribute("currentNecesidadesPage", paginaEfectiva);
      model.addAttribute("totalNecesidadesPages", 1);
      model.addAttribute("necesidadesSize", tamanoEfectivo);
      model.addAttribute("totalNecesidadesElements", 0);
    }

    model.addAttribute("necesidadesDisponibles", necesidadesDisponibles);
    return "entidades-beneficiarias/necesidades";
  }

  @GetMapping("/entidades-beneficiarias/dashboard/opciones-subcategoria")
  @ResponseBody
  public String opcionesSubcategoriaHTMX(@RequestParam(required = false) Long categoriaId) {

    if (categoriaId == null) {
      return "<option value=\"\">Seleccione una categoría primero</option>";
    }

    List<SubcategoriaResponse> subcategorias = subcategoriaService.findAllByCategoriaId(categoriaId);

    StringBuilder html = new StringBuilder("<option value=\"\">Seleccione una subcategoría...</option>");
    for (SubcategoriaResponse sub : subcategorias) {
      String unidad = (sub.unidadDePeso() != null && !sub.unidadDePeso().isBlank())
          ? " (" + sub.unidadDePeso() + ")"
          : "";
      html.append("<option value=\"").append(sub.id()).append("\">")
          .append(sub.nombre()).append(unidad)
          .append("</option>");
    }
    return html.toString();
  }
  @GetMapping("/entidades-beneficiarias/necesidades/fragmento-necesidades")
  public String paginarNecesidades(
    @RequestParam(defaultValue = "0") Integer page,
    @RequestParam(defaultValue = "10") Integer size,
    @SessionAttribute("userId") Long userId,
    Model model) {

    int paginaEfectiva = page != null ? Math.max(0, page) : 0;
    int tamanoEfectivo = (size != null && size > 0 && size <= 100) ? size : DEFAULT_SIZE_NECESIDADES;

    try {
      Long id = entidadBeneficiariaService.findByUserId(userId).id();
      var necesidadesPage = entidadBeneficiariaService.findNecesidadesById(id, paginaEfectiva, tamanoEfectivo);

      model.addAttribute("necesidadesDisponibles", true);
      model.addAttribute("necesidades", necesidadesPage.content());
      model.addAttribute("currentNecesidadesPage", paginaEfectiva);
      model.addAttribute("totalNecesidadesPages", necesidadesPage.totalPages());
      model.addAttribute("necesidadesSize", tamanoEfectivo);
      model.addAttribute("totalNecesidadesElements", necesidadesPage.totalElements());

    } catch (RuntimeException e) {
      log.warn("Fragmento de necesidades no disponible | userId={} mensaje={}", userId, e.getMessage());
      model.addAttribute("necesidadesDisponibles", false);
      model.addAttribute("necesidades", List.of());
      model.addAttribute("currentNecesidadesPage", paginaEfectiva);
      model.addAttribute("totalNecesidadesPages", 1);
      model.addAttribute("necesidadesSize", tamanoEfectivo);
      model.addAttribute("totalNecesidadesElements", 0);
    }

    return "entidades-beneficiarias/necesidades :: tabla-necesidades";
  }

  // CREACIÓN DE NUEVA NECESIDAD (POST)
  @PostMapping("/entidades-beneficiarias/necesidades")
  public String crearNecesidad(
      @RequestParam(required = false) Long categoriaId,
      @RequestParam(required = false) Long subcategoriaId,
      @RequestParam(required = false) Integer cantidadObjetivo,
      @RequestParam(required = false) String descripcion,
      @RequestParam(required = false) String periodo,
      @SessionAttribute("userId") Long userId,
      RedirectAttributes redirectAttributes) {

    try {
      EntidadBeneficiariaResponse entidad = entidadBeneficiariaService.findByUserId(userId);
      Long id = entidad.id();
      List<String> errores = new ArrayList<>();
      Map<String, String> erroresCampos = new HashMap<>();

      if (categoriaId == null) {
        erroresCampos.put("categoriaId", "Debe seleccionar una categoría.");
      }
      if (subcategoriaId == null) {
        String msg = "Se debe especificar una subcategoría.";
        errores.add(msg);
        erroresCampos.put("subcategoriaId", msg);
      }
      if (descripcion == null || descripcion.isBlank()) {
        String msg = "Se debe especificar una descripción.";
        errores.add(msg);
        erroresCampos.put("descripcion", msg);
      }
      if (cantidadObjetivo == null || cantidadObjetivo < 1) {
        String msg = "Se debe especificar una cantidad objetivo mayor a cero.";
        errores.add(msg);
        erroresCampos.put("cantidadObjetivo", msg);
      }

      if (!errores.isEmpty()) {
        redirectAttributes.addFlashAttribute("erroresValidacion", errores);
        redirectAttributes.addFlashAttribute("erroresCampos", erroresCampos);
        redirectAttributes.addFlashAttribute("abrirModalError", true);
        redirectAttributes.addFlashAttribute("prevCategoriaId", categoriaId);
        redirectAttributes.addFlashAttribute("prevSubcategoriaId", subcategoriaId);
        redirectAttributes.addFlashAttribute("prevDescripcion", descripcion);
        redirectAttributes.addFlashAttribute("prevCantidadObjetivo", cantidadObjetivo);
        redirectAttributes.addFlashAttribute("prevPeriodo", periodo);
        return "redirect:/entidades-beneficiarias/necesidades";
      }

      String periodoSaneado = (periodo != null && !periodo.isBlank()) ? periodo : null;

      NecesidadCreateRequest request = new NecesidadCreateRequest(
          id,
          subcategoriaId,
          cantidadObjetivo,
          descripcion,
          periodoSaneado
      );
      necesidadService.create(request);
      redirectAttributes.addFlashAttribute("mensajeExito", "La necesidad fue registrada exitosamente.");

    } catch (WebClientResponseException ex) {
      redirectAttributes.addFlashAttribute("mensajeError", extraerMensajeError(ex));
    } catch (Exception ex) {
      redirectAttributes.addFlashAttribute("mensajeError", extraerMensajeError(ex));
    }

    return "redirect:/entidades-beneficiarias/necesidades";
  }

  @PostMapping("/entidades-beneficiarias/necesidades/eliminar")
  public String eliminarNecesidad(
      @RequestParam(required = false) Long necesidadId,
      RedirectAttributes redirectAttributes) {

    try {
      necesidadService.delete(necesidadId);
      redirectAttributes.addFlashAttribute("mensajeExito", "La necesidad fue eliminada correctamente.");
    } catch (WebClientResponseException ex) {
      // Cambiado a addFlashAttribute
      redirectAttributes.addFlashAttribute("mensajeError", extraerMensajeError(ex));
    } catch (Exception ex) {
      // Cambiado a addFlashAttribute
      redirectAttributes.addFlashAttribute("mensajeError", extraerMensajeError(ex));
    }

    return "redirect:/entidades-beneficiarias/necesidades";
  }

  @PostMapping("/entidades-beneficiarias/necesidades/evaluar-recurrentes")
  public String evaluarNecesidadesRecurrentes(RedirectAttributes redirectAttributes) {
    try {
      int renovadas = necesidadService.evaluarRecurrentesVencidas();
      if (renovadas > 0) {
        String sufijo = renovadas == 1 ? "necesidad recurrente vencida" : "necesidades recurrentes vencidas";
        redirectAttributes.addFlashAttribute(
            "mensajeExito",
            "Evaluación ejecutada: se renovó automáticamente " + renovadas + " " + sufijo + "."
        );
      } else {
        redirectAttributes.addFlashAttribute(
            "mensajeExito",
            "Evaluación ejecutada: no había necesidades recurrentes vencidas pendientes de renovación."
        );
      }
    } catch (WebClientResponseException ex) {
      redirectAttributes.addFlashAttribute("mensajeError", extraerMensajeError(ex));
    } catch (Exception ex) {
      redirectAttributes.addFlashAttribute("mensajeError", extraerMensajeError(ex));
    }

    return "redirect:/entidades-beneficiarias/necesidades";
  }

  private String extraerMensajeError(Exception e) {
    if (e instanceof WebClientResponseException wcre) {
      try {
        ErrorResponse err = wcre.getResponseBodyAs(ErrorResponse.class);
        if (err != null && err.message() != null && !err.message().isBlank()) {
          return err.message();
        }
      } catch (Exception ex) {
        //log.trace("No se pudo deserializar el cuerpo del error como ErrorResponse: {}", ex.getMessage());
      }
      return "Error de comunicación con el servicio de donaciones (" + wcre.getStatusCode().value() + ").";
    }
    return e.getMessage() != null ? e.getMessage() : "Ocurrió un error inesperado al procesar la solicitud.";
  }

}
