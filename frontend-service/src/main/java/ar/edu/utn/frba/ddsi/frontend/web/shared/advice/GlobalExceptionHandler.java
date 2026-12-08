package ar.edu.utn.frba.ddsi.frontend.web.shared.advice;

import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.net.URI;
import java.util.Map;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

  private static final String MSG_TECNICO =
    "El sistema está experimentando fallos tecnicos. Por favor, reintente en unos minutos.";

  // Backend inalcanzable: sin respuesta HTTP (connection refused, timeout, DNS)
  @ExceptionHandler(WebClientRequestException.class)
  public String handleBackendUnreachable(WebClientRequestException ex, RedirectAttributes ra) {
    log.error("Backend inalcanzable desde frontend | uri={} mensaje={}", ex.getUri(), ex.getMessage(), ex);
    ra.addFlashAttribute("error", MSG_TECNICO);
    return "redirect:/mantenimiento";
  }

  @ExceptionHandler(AccessDeniedException.class)
  public String handleAccessDenied(AccessDeniedException ex) {
    log.warn("Acceso denegado en frontend | mensaje={}", ex.getMessage());
    return "redirect:/403";
  }

  // Backend respondió con error: se decide por status
  @ExceptionHandler(WebClientResponseException.class)
  public String handleBackendError(WebClientResponseException ex, HttpServletRequest req, RedirectAttributes ra) {
    int status = ex.getStatusCode().value();
    ErrorResponse err = parse(ex);

    if (status >= 500) {
      log.error("Error 5xx devuelto por backend | status={} path={} body={}",
          status, req.getRequestURI(), ex.getResponseBodyAsString(), ex);
      ra.addFlashAttribute("error", MSG_TECNICO);
      return "redirect:/mantenimiento";
    }

    log.warn("Error 4xx devuelto por backend | status={} path={} body={}",
        status, req.getRequestURI(), ex.getResponseBodyAsString());

    switch (status) {
      case 401:
        req.getSession().invalidate();
        return "redirect:/login?error=unauthorized";
      case 403:
        ra.addFlashAttribute("error", "No tiene permisos para realizar esta acción.");
        return "redirect:/403";
      case 404:
        ra.addFlashAttribute("error", messageOr(err, "El registro que intenta buscar no existe o fue eliminado."));
        return "redirect:/404";
      default: // 400, 409, 422...
        ra.addFlashAttribute("error", messageOr(err, "No se pudo completar la operación."));
        if (err != null && err.details() != null) {
          ra.addFlashAttribute("fieldErrors", err.details());
        }
        return "redirect:" + previousPage(req);
    }
  }

  @ExceptionHandler(NoResourceFoundException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public String handleNoResourceFound(NoResourceFoundException ex, Model model) {
    log.debug("Recurso estático o ruta no encontrada | path={}", ex.getResourcePath());
    model.addAttribute("titulo", "Página no encontrada");
    return "error/404";
  }

  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public String handleMethodNotSupported(HttpRequestMethodNotSupportedException ex, HttpServletRequest req, RedirectAttributes ra) {
    log.warn("Método HTTP no soportado | method={} uri={} mensaje={}", ex.getMethod(), req.getRequestURI(), ex.getMessage());
    ra.addFlashAttribute("error", "Método HTTP no soportado para la solicitud.");
    return "redirect:" + previousPage(req);
  }

  @ExceptionHandler(MaxUploadSizeExceededException.class)
  public Object handleMaxUploadSizeExceeded(MaxUploadSizeExceededException ex, HttpServletRequest req, RedirectAttributes ra) {
    String mensaje = "El archivo supera el tamaño máximo permitido. Elegí un archivo más liviano y probá de nuevo.";
    log.warn("Archivo multipart rechazado por exceder el tamaño máximo | path={} mensaje={}", req.getRequestURI(), ex.getMessage());
    String accept = req.getHeader("Accept");
    if (accept != null && accept.contains("application/json")) {
      return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE).body(Map.of("mensaje", mensaje));
    }
    ra.addFlashAttribute("mensajeError", mensaje);
    ra.addFlashAttribute("error", mensaje);
    return "redirect:" + previousPage(req);
  }

  // Errores propios del front
  @ExceptionHandler(Exception.class)
  public String handleUnexpected(Exception ex, RedirectAttributes ra) {
    log.error("Error inesperado en frontend | exception={} mensaje={}",
        ex.getClass().getSimpleName(), ex.getMessage(), ex);
    ra.addFlashAttribute("error", "Ocurrió un error inesperado. Por favor, reintente.");
    return "redirect:/";
  }

  private String messageOr(ErrorResponse err, String fallback) {
    return err != null && err.message() != null ? err.message() : fallback;
  }

  private ErrorResponse parse(WebClientResponseException ex) {
    try {
      return ex.getResponseBodyAs(ErrorResponse.class);
    } catch (Exception e) {
      return null;
    }
  }

  // Solo se vuelve al referer en no-GET (evita loops) y si es del mismo host (evita open redirect)
  private String previousPage(HttpServletRequest req) {
    String referer = req.getHeader("Referer");
    if ("GET".equalsIgnoreCase(req.getMethod()) || referer == null) {
      return "/";
    }
    try {
      URI uri = URI.create(referer);
      if (req.getServerName().equals(uri.getHost()) && uri.getRawPath() != null && !uri.getRawPath().isEmpty()) {
        return uri.getRawPath();
      }
    } catch (IllegalArgumentException ignored) {
    }
    return "/";
  }
}