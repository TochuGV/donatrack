package ar.edu.utn.frba.ddsi.frontend.users.donantes.controllers;

import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaHumana.PersonaHumanaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaHumana.MedioContactoHumanoDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaJuridica.PersonaJuridicaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.PersonaJuridicaService;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donante.MetricasDonanteResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donante.InsigniaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.enums.TipoDonante;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.services.DonanteService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('DONANTE')")
public class DonantePerfilController {
  private static final Long DONANTE_ID_MOCK = 1L;
  private static final TipoDonante TIPO_DONANTE_MOCK = TipoDonante.JURIDICA;

  private final PersonaHumanaService personaHumanaService;
  private final PersonaJuridicaService personaJuridicaService;
  private final DonanteService donanteService;

  @GetMapping({"/donantes/perfil", "/views/donante/perfil.html"})
  String mostrarPerfil(Model model) {
    model.addAttribute("tipoDonante", TIPO_DONANTE_MOCK.name());
    try {
      if (TIPO_DONANTE_MOCK == TipoDonante.HUMANA) {
        PersonaHumanaResponse persona = personaHumanaService.findById(DONANTE_ID_MOCK);
        model.addAttribute("personaHumana", persona);
        List<MedioContactoHumanoDTO> contactos = persona.contactos() == null
            ? List.of()
            : persona.contactos();
        model.addAttribute("contactosPerfil", contactos);
        model.addAttribute("contactoPrincipal", contactos.stream()
            .filter(MedioContactoHumanoDTO::esPreferido)
            .findFirst().orElse(contactos.isEmpty() ? null : contactos.getFirst()));
      } else {
        PersonaJuridicaResponse persona = personaJuridicaService.findById(DONANTE_ID_MOCK);
        model.addAttribute("personaJuridica", persona);
        List<MedioContactoDTO> contactos = persona.contactos() == null
            ? List.of()
            : persona.contactos();
        model.addAttribute("contactosPerfil", contactos);
        model.addAttribute("contactoPrincipal", contactos.isEmpty() ? null : contactos.getFirst());
      }
    } catch (WebClientResponseException | WebClientRequestException ex) {
      model.addAttribute("errorPerfil", "No se pudo cargar el perfil. Intente nuevamente más tarde.");
    }
    cargarMetricas(model);
    return "donantes/perfil";
  }

  private void cargarMetricas(Model model) {
    String categoriaActual = "No disponible";
    int cantidadInsignias = 0;
    String errorMetricas = null;
    try {
      MetricasDonanteResponse metricas = donanteService.findMetricas(DONANTE_ID_MOCK, TIPO_DONANTE_MOCK);
      if (metricas != null && metricas.categoria() != null) categoriaActual = metricas.categoria();
    } catch (WebClientResponseException | WebClientRequestException ex) {
      errorMetricas = "No se pudo cargar la categoría actual.";
    }
    try {
      List<InsigniaResponse> insignias = donanteService.findInsignias(DONANTE_ID_MOCK, TIPO_DONANTE_MOCK);
      cantidadInsignias = insignias == null ? 0 : insignias.size();
    } catch (WebClientResponseException | WebClientRequestException ex) {
      errorMetricas = errorMetricas == null
          ? "No se pudieron cargar las insignias."
          : errorMetricas + " No se pudieron cargar las insignias.";
    }
    model.addAttribute("categoriaActual", categoriaActual);
    model.addAttribute("cantidadInsignias", cantidadInsignias);
    model.addAttribute("errorMetricas", errorMetricas);
  }

  @PreAuthorize("hasRole('DONANTE') and hasAnyAuthority('VER_DONACION')")
  @PutMapping("/donantes/perfil/humana")
  @ResponseBody
  ResponseEntity<Map<String, String>> actualizarPerfilHumano(
      @Valid @RequestBody PersonaHumanaUpdateRequest request) {
    if (TIPO_DONANTE_MOCK != TipoDonante.HUMANA) {
      return ResponseEntity.badRequest().body(Map.of("mensaje", "El perfil no corresponde a una persona humana."));
    }
    try {
      personaHumanaService.update(DONANTE_ID_MOCK, request);
      return ResponseEntity.ok(Map.of("mensaje", "El perfil se actualizó correctamente."));
    } catch (WebClientResponseException ex) {
      return ResponseEntity.status(ex.getStatusCode()).body(Map.of(
          "mensaje", "No se pudo actualizar el perfil. Revise los datos ingresados."));
    } catch (WebClientRequestException ex) {
      return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
          "mensaje", "No se pudo conectar con el servicio de donaciones."));
    }
  }

  @PutMapping("/donantes/perfil/juridica")
  @ResponseBody
  ResponseEntity<Map<String, String>> actualizarPerfilJuridico(
      @Valid @RequestBody PersonaJuridicaUpdateRequest request) {
    if (TIPO_DONANTE_MOCK != TipoDonante.JURIDICA) {
      return ResponseEntity.badRequest().body(Map.of("mensaje", "El perfil no corresponde a una persona jurídica."));
    }
    try {
      personaJuridicaService.update(DONANTE_ID_MOCK, request);
      return ResponseEntity.ok(Map.of("mensaje", "El perfil se actualizó correctamente."));
    } catch (WebClientResponseException ex) {
      return ResponseEntity.status(ex.getStatusCode()).body(Map.of(
          "mensaje", "No se pudo actualizar el perfil. Revise los datos ingresados."));
    } catch (WebClientRequestException ex) {
      return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
          "mensaje", "No se pudo conectar con el servicio de donaciones."));
    }
  }
}
