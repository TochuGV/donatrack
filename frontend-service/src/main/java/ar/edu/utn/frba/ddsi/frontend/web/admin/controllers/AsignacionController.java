package ar.edu.utn.frba.ddsi.frontend.web.admin.controllers;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.CandidatoEntidadResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.CandidatosAsignacionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.FiltrosDonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.AsignacionService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.DonacionService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AsignacionController {

  private static final Pattern PATTERN_MESSAGE = Pattern.compile("\"message\"\\s*:\\s*\"([^\"]+)\"");
  private static final Pattern PATTERN_MENSAJE = Pattern.compile("\"mensaje\"\\s*:\\s*\"([^\"]+)\"");
  private static final Pattern PATTERN_ERROR   = Pattern.compile("\"error\"\\s*:\\s*\"([^\"]+)\"");

  private final AsignacionService asignacionService;
  private final DonacionService donacionService;


  @GetMapping({"/admin/asignaciones", "/views/admin/asignaciones.html"})
  public String mostrarAsignaciones(Model model) {
    var donacionesEnDeposito = intentar(this::obtenerDonacionesEnDeposito);
    boolean asignacionesDisponibles = donacionesEnDeposito.isPresent();

    Optional<List<CandidatosAsignacionResponse>> rankingsDelDia = asignacionesDisponibles
        ? intentar(asignacionService::obtenerRankingsDelDia)
        : Optional.empty();

    boolean errorRankings = asignacionesDisponibles && rankingsDelDia.isEmpty();
    List<CandidatosAsignacionResponse> candidatosList = rankingsDelDia.orElse(List.of());
    boolean rankingsDisponibles = candidatosList.stream().anyMatch(this::tieneAlgunCandidato);

    Set<Long> candidatosIds = candidatosList.stream()
        .filter(this::tieneAlgunCandidato)
        .map(CandidatosAsignacionResponse::idDonacion)
        .filter(Objects::nonNull)
        .collect(Collectors.toSet());

    List<DonacionResponse> donaciones = donacionesEnDeposito.orElse(List.of());
    List<DonacionResponse> donacionesOrdenadas = donaciones.stream()
        .sorted(Comparator
            .comparing((DonacionResponse d) -> candidatosIds.contains(d.id())).reversed()
            .thenComparing(DonacionResponse::id, Comparator.nullsLast(Comparator.reverseOrder())))
        .toList();

    model.addAttribute("asignacionesDisponibles", asignacionesDisponibles);
    model.addAttribute("rankingsDisponibles", rankingsDisponibles);
    model.addAttribute("errorRankings", errorRankings);
    model.addAttribute("candidatosDelDia", candidatosList);
    model.addAttribute("candidatosIds", candidatosIds);
    model.addAttribute("donacionesPendientes", donacionesOrdenadas);

    return "admin/asignaciones";
  }

  @GetMapping("/admin/asignaciones/rankings")
  @ResponseBody
  public ResponseEntity<?> obtenerRankingsDelDiaJson() {
    try {
      List<CandidatosAsignacionResponse> rankings = asignacionService.obtenerRankingsDelDia();
      return ResponseEntity.ok(rankings != null ? rankings : List.of());
    } catch (Exception ex) {
      log.error("Error obteniendo rankings de asignación del día", ex);
      return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
          .body(Map.of("mensaje", "No se pudieron cargar las recomendaciones del algoritmo en este momento."));
    }
  }

  private boolean tieneAlgunCandidato(CandidatosAsignacionResponse candidato) {
    if (candidato == null || candidato.ranking() == null) {
      return false;
    }
    return candidato.ranking().stream()
        .filter(Objects::nonNull)
        .anyMatch(r -> r.candidatos() != null && !r.candidatos().isEmpty());
  }

  @GetMapping("/admin/asignaciones/donaciones/{id}/candidatos")
  @ResponseBody
  public ResponseEntity<List<CandidatoEntidadResponse>> obtenerCandidatosParaDonacion(@PathVariable Long id) {
    try {
      List<CandidatoEntidadResponse> candidatos = asignacionService.obtenerCandidatosParaDonacion(id);
      return ResponseEntity.ok(candidatos);
    } catch (Exception ex) {
      log.error("Error obteniendo candidatos de asignación | donacionId={}", id, ex);
      return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }
  }

  //Esto ahora no retorna mas un ResponseBody, sino que recarga la pagina y muestra un mensaje por flash attribute si funciono o no
@PreAuthorize("hasRole('ADMIN') and hasAnyAuthority('ASIGNAR_DONACION')")
@PostMapping("/admin/asignaciones/{idDonacion}/confirmar")
public String confirmarAsignacion(
    @PathVariable Long idDonacion,
    @RequestParam Long idNecesidadElegida,
    RedirectAttributes redirectAttributes) {

  try {
    asignacionService.confirmarAsignacion(idDonacion, idNecesidadElegida);

    redirectAttributes.addFlashAttribute("mensajeExito", "¡Asignación confirmada con éxito!");

  } catch (WebClientResponseException ex) {
    log.error("Error del backend confirmando asignación | donacionId={} necesidadId={} status={}",
        idDonacion, idNecesidadElegida, ex.getStatusCode().value(), ex);
    redirectAttributes.addFlashAttribute("mensajeError", extraerMensajeError(ex));

  } catch (Exception ex) {
    log.error("Error inesperado confirmando asignación | donacionId={} necesidadId={}",
        idDonacion, idNecesidadElegida, ex);
    redirectAttributes.addFlashAttribute("mensajeError", "Ocurrió un error inesperado al procesar la asignación.");
  }


  return "redirect:/admin/asignaciones";
}

  private String extraerMensajeError(WebClientResponseException ex) {
    String body = ex.getResponseBodyAsString();
    if (!body.isBlank()) {
      Matcher mMessage = PATTERN_MESSAGE.matcher(body);
      if (mMessage.find()) {
        return mMessage.group(1);
      }
      Matcher mMensaje = PATTERN_MENSAJE.matcher(body);
      if (mMensaje.find()) {
        return mMensaje.group(1);
      }
      Matcher mError = PATTERN_ERROR.matcher(body);
      if (mError.find()) {
        return mError.group(1);
      }
    }
    return "Error devuelto por el backend (código " + ex.getStatusCode().value() + ").";
  }

  @PreAuthorize("hasRole('ADMIN') and hasAnyAuthority('ASIGNAR_DONACION')")
  @PostMapping("/admin/asignaciones/rankings")
  public String generarRankingsDelDia(RedirectAttributes redirectAttributes) {
    try {
      asignacionService.generarRankingsDelDia();
      redirectAttributes.addFlashAttribute("mensajeExito",
          "Recomendaciones calculadas correctamente. Los rankings del día ya se actualizaron.");
    } catch (Exception ex) {
      log.error("Error ejecutando cálculo de recomendaciones | mensaje={}", ex.getMessage(), ex);
      redirectAttributes.addFlashAttribute("mensajeError",
          "No se pudo conectar con el servicio de donaciones para calcular las recomendaciones. Probá de nuevo en unos instantes.");
    }
    return "redirect:/admin/asignaciones";
  }

  private List<DonacionResponse> obtenerDonacionesEnDeposito() {
    FiltrosDonacionDTO filtros = FiltrosDonacionDTO.soloEstado("EN_DEPOSITO");
    List<DonacionResponse> donaciones = new ArrayList<>();
    int pagina = 0;
    PageResponse<DonacionResponse> respuesta;
    do {
      respuesta = donacionService.findAllFiltered(filtros, pagina++, 100);
      if (respuesta != null && respuesta.content() != null) {
        donaciones.addAll(respuesta.content());
      }
    } while (respuesta != null && pagina < respuesta.totalPages());
    return donaciones;
  }

  private <T> Optional<T> intentar(Supplier<T> consulta) {
    try {
      return Optional.ofNullable(consulta.get());
    } catch (RuntimeException ex) {
      log.warn("No se pudieron obtener datos de asignaciones desde el backend | mensaje={}", ex.getMessage());
      return Optional.empty();
    }
  }
}
