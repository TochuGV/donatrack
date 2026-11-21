package ar.edu.utn.frba.ddsi.frontend.web.admin.controllers;

import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.CandidatoEntidadResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.CandidatosAsignacionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.FiltrosDonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.AsignacionService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.DonacionService;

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
    var rankingsDelDia = intentar(asignacionService::obtenerRankingsDelDia, model);
    var donacionesEnDeposito = intentar(() -> donacionService.findAllFiltered(
        FiltrosDonacionDTO.soloEstado("EN_DEPOSITO")), model);

    List<CandidatosAsignacionResponse> candidatosList = rankingsDelDia.orElse(List.of());
    boolean rankingsDisponibles = !candidatosList.isEmpty();

    Set<Long> candidatosIds = candidatosList.stream()
        .map(CandidatosAsignacionResponse::idDonacion)
        .filter(Objects::nonNull)
        .collect(Collectors.toSet());

    List<DonacionResponse> donaciones = donacionesEnDeposito.orElse(List.of());
    List<DonacionResponse> donacionesOrdenadas = donaciones.stream()
        .sorted(Comparator
            .comparing((DonacionResponse d) -> candidatosIds.contains(d.id())).reversed()
            .thenComparing(DonacionResponse::id, Comparator.nullsLast(Comparator.reverseOrder())))
        .toList();

    model.addAttribute("rankingsDisponibles", rankingsDisponibles);
    model.addAttribute("candidatosDelDia", candidatosList);
    model.addAttribute("candidatosIds", candidatosIds);
    model.addAttribute("donacionesPendientes", donacionesOrdenadas);

    return "admin/asignaciones";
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
/*
  @PreAuthorize("hasRole('ADMIN') and hasAnyAuthority('ASIGNAR_DONACION')")
  @PostMapping("/admin/asignaciones/{idDonacion}/confirmar")
  @ResponseBody
  public ResponseEntity<Map<String, String>> confirmarAsignacion(
      @PathVariable Long idDonacion,
      @RequestParam Long idNecesidadElegida) {
    try {
      DonacionResponse respuesta = asignacionService.confirmarAsignacion(idDonacion, idNecesidadElegida);
      return ResponseEntity.ok(Map.of(
          "mensaje", "Asignación confirmada con éxito.",
          "estado", respuesta != null && respuesta.estadoDonacion() != null ? respuesta.estadoDonacion() : "ASIGNACION_REALIZADA"
      ));
    } catch (WebClientResponseException ex) {
      LOGGER.error("Error devuelto por el backend al confirmar asignación (status {}): {}",
          ex.getStatusCode(), ex.getResponseBodyAsString(), ex);
      return ResponseEntity.status(ex.getStatusCode())
          .body(Map.of("mensaje", extraerMensajeError(ex)));
    } catch (Exception ex) {
      LOGGER.error("Fallo inesperado al confirmar asignación", ex);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("mensaje", "Ocurrió un error inesperado al procesar la asignación."));
    }
  }*/

  //Esto ahora no retorna mas un ResponseBody, sino que recarga la pagina y muestra un mensaje por flash attribute si funciono o no
@PreAuthorize("hasRole('ADMIN') and hasAnyAuthority('ASIGNAR_DONACION')")
@PostMapping("/admin/asignaciones/{idDonacion}/confirmar")
public String confirmarAsignacion(
    @PathVariable Long idDonacion,
    @RequestParam Long idNecesidadElegida,
    RedirectAttributes redirectAttributes) {

  try {
    DonacionResponse respuesta = asignacionService.confirmarAsignacion(idDonacion, idNecesidadElegida);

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

  private <T> Optional<T> intentar(Supplier<T> consulta, Model model) {
    try {
      return Optional.ofNullable(consulta.get());
    } catch (RuntimeException ex) {
      log.warn("No se pudieron obtener datos de asignaciones desde el backend | mensaje={}", ex.getMessage());
      model.addAttribute("mensajeError", "503 - No se pudo sincronizar la información con el servicio de donaciones.");
      return Optional.empty();
    }
  }
}
