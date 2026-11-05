package ar.edu.utn.frba.ddsi.frontend.web.donantes.controllers;

import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.UsuarioContraseniaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.UsuarioNombreUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.services.UsuarioService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.PersonaHumanaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.MedioContactoHumanoDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaJuridica.PersonaJuridicaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.PersonaJuridicaService;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donante.MetricasDonanteResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donante.InsigniaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.enums.TipoDonante;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.services.DonanteService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('DONANTE')")
public class DonantePerfilController {
  private final PersonaHumanaService personaHumanaService;
  private final PersonaJuridicaService personaJuridicaService;
  private final DonanteService donanteService;
  private final UsuarioService usuarioService;

  @GetMapping({"/donantes/perfil", "/views/donante/perfil.html"})
  public String mostrarPerfil(
      @SessionAttribute("userId") Long userId,
      Model model) {

    try {
      Map<Long, String> parIdTipoDonante = this.obtenerIdDonante(userId);
      Map.Entry<Long, String> entry = parIdTipoDonante.entrySet().iterator().next();
      Long donanteId = entry.getKey();
      TipoDonante tipoDonante = TipoDonante.valueOf(entry.getValue());

      model.addAttribute("tipoDonante", tipoDonante.name());

      if (tipoDonante == TipoDonante.HUMANA) {
        PersonaHumanaResponse persona = personaHumanaService.findById(donanteId);
        model.addAttribute("personaHumana", persona);
        List<MedioContactoHumanoDTO> contactos = persona.contactos() == null
            ? List.of()
            : persona.contactos();
        model.addAttribute("contactosPerfil", contactos);
        model.addAttribute("contactoPrincipal", contactos.stream()
            .filter(MedioContactoHumanoDTO::esPreferido)
            .findFirst().orElse(contactos.isEmpty() ? null : contactos.getFirst()));
      } else {
        PersonaJuridicaResponse persona = personaJuridicaService.findById(donanteId);
        model.addAttribute("personaJuridica", persona);
        List<MedioContactoDTO> contactos = persona.contactos() == null
            ? List.of()
            : persona.contactos();
        model.addAttribute("contactosPerfil", contactos);
        model.addAttribute("contactoPrincipal", contactos.isEmpty() ? null : contactos.getFirst());
      }

      cargarMetricas(donanteId, tipoDonante, model);

    } catch (WebClientResponseException | WebClientRequestException ex) {
      log.error("Error al obtener datos del perfil para el usuario {}: {}", userId, ex.getMessage());
      model.addAttribute("errorPerfil", "No se pudo cargar el perfil. Intente nuevamente más tarde.");
    } catch (Exception ex) {
      log.error("Error inesperado en perfil para usuario {}: {}", userId, ex.getMessage());
      model.addAttribute("errorPerfil", "No se encontró un perfil asociado a su usuario.");
    }

    return "donantes/perfil";
  }

  private void cargarMetricas(Long donanteId, TipoDonante tipoDonante, Model model) {
    String categoriaActual = "No disponible";
    int cantidadInsignias = 0;
    String errorMetricas = null;
    try {
      MetricasDonanteResponse metricas = donanteService.findMetricas(donanteId, tipoDonante);
      if (metricas != null && metricas.categoria() != null) {
        categoriaActual = metricas.categoria();
      }
    } catch (WebClientResponseException | WebClientRequestException ex) {
      errorMetricas = "No se pudo cargar la categoría actual.";
    }

    try {
      List<InsigniaResponse> insignias = donanteService.findInsignias(donanteId, tipoDonante);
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

  //@PreAuthorize("hasRole('DONANTE') and hasAnyAuthority('VER_DONACION')")
  @PutMapping("/donantes/perfil/humana")
  @ResponseBody
  public ResponseEntity<Map<String, String>> actualizarPerfilHumano(
      @SessionAttribute("userId") Long userId,
      @Valid @RequestBody PersonaHumanaUpdateRequest request) {

    try {
      Map<Long, String> parIdTipoDonante = this.obtenerIdDonante(userId);
      Map.Entry<Long, String> entry = parIdTipoDonante.entrySet().iterator().next();
      Long donanteId = entry.getKey();
      TipoDonante tipoDonante = TipoDonante.valueOf(entry.getValue());

      if (tipoDonante != TipoDonante.HUMANA) {
        return ResponseEntity.badRequest().body(Map.of("mensaje", "El perfil no corresponde a una persona humana."));
      }

      personaHumanaService.update(donanteId, request);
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

  @PutMapping("/donantes/perfil/juridica")
  @ResponseBody
  public ResponseEntity<Map<String, String>> actualizarPerfilJuridico(
      @SessionAttribute("userId") Long userId,
      @Valid @RequestBody PersonaJuridicaUpdateRequest request) {

    try {
      Map<Long, String> parIdTipoDonante = this.obtenerIdDonante(userId);
      Map.Entry<Long, String> entry = parIdTipoDonante.entrySet().iterator().next();
      Long donanteId = entry.getKey();
      TipoDonante tipoDonante = TipoDonante.valueOf(entry.getValue());

      if (tipoDonante != TipoDonante.JURIDICA) {
        return ResponseEntity.badRequest().body(Map.of("mensaje", "El perfil no corresponde a una persona jurídica."));
      }
      personaJuridicaService.update(donanteId, request);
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

  private Map<Long, String> obtenerIdDonante(Long userId) {
    try {
      PersonaHumanaResponse personaHumana = this.personaHumanaService.findByUserId(userId);
      if (personaHumana != null) {
        return Map.of(personaHumana.id(), "HUMANA");
      }
    } catch (Exception ignored) {}

    try {
      PersonaJuridicaResponse personaJuridica = this.personaJuridicaService.findByUserId(userId);
      if (personaJuridica != null) {
        return Map.of(personaJuridica.id(), "JURIDICA");
      }
    } catch (Exception ignored) {}

    throw new IllegalStateException("El usuario " + userId + " no tiene un perfil de donante asociado.");
  }

  @PostMapping("/donantes/perfil/usuario/nombre")
  public String cambiarNombreUsuario(
    @RequestParam String nombre,
    @RequestParam String contraseniaActual,
    HttpSession session,
    RedirectAttributes redirectAttributes) {
    try {
      usuarioService.cambiarNombre(new UsuarioNombreUpdateRequest(nombre, contraseniaActual));
      session.invalidate();
      return "redirect:/login?cuentaActualizada";
    } catch (WebClientResponseException ex) {
      String mensaje = ex.getStatusCode().value() == 409
        ? "Ese nombre de usuario ya está en uso."
        : ex.getStatusCode().value() == 401
          ? "La contraseña actual es incorrecta."
          : "No se pudo actualizar el nombre de usuario.";
      redirectAttributes.addFlashAttribute("errorUsuario", mensaje);
      return "redirect:/donantes/perfil";
    } catch (WebClientRequestException ex) {
      redirectAttributes.addFlashAttribute("errorUsuario", "No se pudo conectar con el servicio de autenticación.");
      return "redirect:/donantes/perfil";
    }
  }

  @PostMapping("/donantes/perfil/usuario/contrasenia")
  public String cambiarContraseniaUsuario(
    @RequestParam String contraseniaActual,
    @RequestParam String contraseniaNueva,
    HttpSession session,
    RedirectAttributes redirectAttributes) {
    try {
      usuarioService.cambiarContrasenia(new UsuarioContraseniaUpdateRequest(contraseniaActual, contraseniaNueva));
      session.invalidate();
      return "redirect:/login?cuentaActualizada";
    } catch (WebClientResponseException ex) {
      String mensaje = ex.getStatusCode().value() == 401
        ? "La contraseña actual es incorrecta."
        : "No se pudo actualizar la contraseña.";
      redirectAttributes.addFlashAttribute("errorUsuario", mensaje);
      return "redirect:/donantes/perfil";
    } catch (WebClientRequestException ex) {
      redirectAttributes.addFlashAttribute("errorUsuario", "No se pudo conectar con el servicio de autenticación.");
      return "redirect:/donantes/perfil";
    }
  }
}