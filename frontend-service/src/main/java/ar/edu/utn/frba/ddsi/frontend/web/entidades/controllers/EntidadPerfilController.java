package ar.edu.utn.frba.ddsi.frontend.web.entidades.controllers;

import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.MedioContactoHumanoDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.enums.TipoDonante;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Controller
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA')")
public class EntidadPerfilController {
  private final EntidadBeneficiariaService entidadBeneficiariaService;

  @GetMapping({"/entidades-beneficiarias/perfil", "/views/entidades-beneficiarias/perfil.html"})
  public String mostrarPerfil(
      @SessionAttribute("userId") Long userId,
      Model model) {
    try {
      EntidadBeneficiariaResponse entidad = entidadBeneficiariaService.findByUserId(userId);

      model.addAttribute("entidad", entidad);

    } catch (WebClientResponseException | WebClientRequestException ex) {
      log.error("Error al obtener datos del perfil para el usuario {}: {}", userId, ex.getMessage());
      model.addAttribute("errorPerfil", "No se pudo cargar el perfil. Intente nuevamente más tarde.");
    } catch (Exception ex) {
      log.error("Error inesperado en perfil para usuario {}: {}", userId, ex.getMessage());
      model.addAttribute("errorPerfil", "No se encontró un perfil asociado a su usuario.");
    }

    return "entidades-beneficiarias/perfil";
  }

  @PutMapping({"/entidades-beneficiarias/perfil", "/views/entidades-beneficiarias/perfil.html"})
  @ResponseBody
  public ResponseEntity<Map<String, String>> actualizarPerfil(
      @SessionAttribute("userId") Long userId,
      @Valid @RequestBody EntidadBeneficiariaUpdateRequest request) {
    try {
      EntidadBeneficiariaResponse entidad = entidadBeneficiariaService.findByUserId(userId);
      entidadBeneficiariaService.update(entidad.id(), request);
      return ResponseEntity.ok(Map.of("mensaje", "El perfil se actualizó correctamente."));
    } catch (WebClientResponseException ex) {
      return ResponseEntity.status(ex.getStatusCode()).body(Map.of(
          "mensaje", "No se pudo actualizar el perfil. Revise los datos ingresados."));
    } catch (WebClientRequestException ex) {
      return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
          "mensaje", "No se pudo conectar con el servicio de donaciones."));
    } catch (Exception ex) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
          "mensaje", "Error interno al procesar la solicitud de actualización."));
    }
  }
}
