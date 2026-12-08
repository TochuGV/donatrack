package ar.edu.utn.frba.ddsi.frontend.web.admin.controllers;

import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.PageDonantesResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.DonanteAdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Slf4j
@Controller
@ResponseBody
@RequiredArgsConstructor
@RequestMapping("/api/admin/donantes")
public class DonanteAdminController {

  private final DonanteAdminService donanteService;

  @GetMapping
  public ResponseEntity<?> buscarDonantes(
          @RequestParam(required = false) String q,
          @RequestParam(defaultValue = "0") int page,
          @RequestParam(defaultValue = "10") int size
  ) {
    if (q == null || q.trim().length() < 3) {
      return ResponseEntity.badRequest().body(
              new ErrorResponse("BAD_REQUEST", "Ingrese al menos 3 caracteres para buscar donantes")
      );
    }

    try {
      PageDonantesResponse response = donanteService.buscarDonantes(q.trim(), page, size);
      return ResponseEntity.ok(response);
    } catch (Exception e) {
      log.error("Error inesperado consultando catálogo de donantes | query={} mensaje={}", q, e.getMessage(), e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
              new ErrorResponse("INTERNAL_ERROR", "No se pudo completar la búsqueda de donantes en este momento.")
      );
    }
  }
}
