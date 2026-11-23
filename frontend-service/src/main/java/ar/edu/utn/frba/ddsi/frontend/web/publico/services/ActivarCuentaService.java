package ar.edu.utn.frba.ddsi.frontend.web.publico.services;

import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.RolDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.UsuarioCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.UsuarioCreateResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.common.VinculoUsuarioRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaDonante.DonanteActivacionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.PersonaHumanaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaJuridica.PersonaJuridicaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.ContactoItemForm;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.DonanteRegistroForm;
import ar.edu.utn.frba.ddsi.frontend.web.admin.mappers.DonanteRegistroViewMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class ActivarCuentaService {

  private final WebClient webClient;
  private final String authServiceUrl;
  private final String donacionesServiceUrl;
  private final String jwtSecret;
  private final DonanteRegistroViewMapper viewMapper;
  private final Set<String> activacionesEnCurso = ConcurrentHashMap.newKeySet();

  public ActivarCuentaService(
      WebClient.Builder webClientBuilder,
      @Value("${autenticacion.service.url}") String authServiceUrl,
      @Value("${donaciones.service.url}") String donacionesServiceUrl,
      @Value("${jwt.secret}") String jwtSecret,
      DonanteRegistroViewMapper viewMapper
  ) {
    this.webClient = webClientBuilder.build();
    this.authServiceUrl = authServiceUrl;
    this.donacionesServiceUrl = donacionesServiceUrl;
    this.jwtSecret = jwtSecret;
    this.viewMapper = viewMapper;
  }

  public DonanteActivacionResponse buscarHumanoParaActivacion(String contacto) {
    try {
      return this.webClient.get()
          .uri(this.donacionesServiceUrl + "/personas-humanas/activacion?contacto={contacto}", contacto)
          .retrieve()
          .bodyToMono(DonanteActivacionResponse.class)
          .block();
    } catch (Exception e) {
      log.error("Error buscando donante para activación | tipo=HUMANA mensaje={}", e.getMessage(), e);
      return new DonanteActivacionResponse(false, "HUMANA", null, false, null, null, null, null, null, List.of());
    }
  }

  public DonanteActivacionResponse buscarJuridicoParaActivacion(String contacto) {
    try {
      return this.webClient.get()
          .uri(this.donacionesServiceUrl + "/personas-juridicas/activacion?contacto={contacto}", contacto)
          .retrieve()
          .bodyToMono(DonanteActivacionResponse.class)
          .block();
    } catch (Exception e) {
      log.error("Error buscando donante para activación | tipo=JURIDICA mensaje={}", e.getMessage(), e);
      return new DonanteActivacionResponse(false, "JURIDICA", null, false, null, null, null, null, null, List.of());
    }
  }

  public UsuarioCreateResponse activarDonanteHumano(Long id, DonanteRegistroForm form) {
    if (id == null) {
      throw new IllegalArgumentException("El identificador del donante no puede ser nulo.");
    }
    String claveBloqueo = "HUMANA:" + id;
    if (!this.activacionesEnCurso.add(claveBloqueo)) {
      throw new IllegalStateException(
          "Tu activación ya se está procesando. Por favor, esperá unos segundos y verificá si ya podés iniciar sesión.");
    }
    try {
      String systemToken = generarSystemToken();

      String email = null;
      if (form.getContactos() != null) {
        for (ContactoItemForm c : form.getContactos()) {
          if (c.getValor() != null && c.getValor().contains("@")) {
            email = c.getValor().trim();
            break;
          }
        }
      }

      String username = (email != null && !email.isBlank())
          ? (email.length() > 50 ? email.substring(0, 50) : email)
          : ("hum-" + id);

      validarUsuario(username, RolDTO.DONANTE, systemToken);

      PersonaHumanaUpdateRequest updateReq = this.viewMapper.toPersonaHumanaUpdateRequest(form);
      actualizarPersonaHumana(id, updateReq, systemToken);

      UsuarioCreateResponse usuario = crearUsuario(username, RolDTO.DONANTE, systemToken);

      vincularPersonaHumana(id, new VinculoUsuarioRequest(usuario.id(), usuario.nombre(), usuario.contrasenia()), systemToken);

      return usuario;
    } finally {
      this.activacionesEnCurso.remove(claveBloqueo);
    }
  }

  public UsuarioCreateResponse activarDonanteJuridico(Long id, DonanteRegistroForm form) {
    if (id == null) {
      throw new IllegalArgumentException("El identificador del donante no puede ser nulo.");
    }
    String claveBloqueo = "JURIDICA:" + id;
    if (!this.activacionesEnCurso.add(claveBloqueo)) {
      throw new IllegalStateException(
          "Tu activación ya se está procesando. Por favor, esperá unos segundos y verificá si ya podés iniciar sesión.");
    }
    try {
      String systemToken = generarSystemToken();

      String email = null;
      if (form.getContactos() != null) {
        for (ContactoItemForm c : form.getContactos()) {
          if (c.getValor() != null && c.getValor().contains("@")) {
            email = c.getValor().trim();
            break;
          }
        }
      }

      String username;
      if (email != null && !email.isBlank()) {
        username = email.length() > 50 ? email.substring(0, 50) : email;
      } else {
        username = "jur-" + id;
      }

      validarUsuario(username, RolDTO.DONANTE, systemToken);

      PersonaJuridicaUpdateRequest updateReq = this.viewMapper.toPersonaJuridicaUpdateRequest(form);
      actualizarPersonaJuridica(id, updateReq, systemToken);

      UsuarioCreateResponse usuario = crearUsuario(username, RolDTO.DONANTE, systemToken);

      vincularPersonaJuridica(id, new VinculoUsuarioRequest(usuario.id(), usuario.nombre(), usuario.contrasenia()), systemToken);

      return usuario;
    } finally {
      this.activacionesEnCurso.remove(claveBloqueo);
    }
  }

  private void validarUsuario(String username, RolDTO rol, String token) {
    try {
      this.webClient.post()
          .uri(this.authServiceUrl + "/usuarios/validaciones")
          .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
          .bodyValue(new UsuarioCreateRequest(username, rol))
          .retrieve()
          .toBodilessEntity()
          .block();
    } catch (WebClientResponseException e) {
      log.error("Error validando disponibilidad de usuario en activación | status={} mensaje={}",
          e.getStatusCode().value(), e.getMessage(), e);
      if (e.getStatusCode().value() == HttpStatus.CONFLICT.value()) {
        throw new IllegalStateException(
            "Ya existe una cuenta registrada con este correo electrónico. Si ya iniciaste la activación anteriormente, intentá iniciar sesión o contactate con la organización.",
            e);
      }
      throw new IllegalStateException(
          "No pudimos validar tu cuenta en este momento. Por favor, intentá nuevamente en unos minutos.",
          e);
    } catch (Exception e) {
      log.error("Error validando disponibilidad de usuario en activación | mensaje={}", e.getMessage(), e);
      throw new IllegalStateException(
          "No pudimos validar tu cuenta en este momento. Por favor, intentá nuevamente en unos minutos.",
          e);
    }
  }

  private UsuarioCreateResponse crearUsuario(String username, RolDTO rol, String token) {
    try {
      return this.webClient.post()
          .uri(this.authServiceUrl + "/usuarios")
          .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
          .bodyValue(new UsuarioCreateRequest(username, rol))
          .retrieve()
          .bodyToMono(UsuarioCreateResponse.class)
          .block();
    } catch (WebClientResponseException e) {
      log.error("Error creando usuario para activación | status={} mensaje={}",
          e.getStatusCode().value(), e.getMessage(), e);
      if (e.getStatusCode().value() == HttpStatus.CONFLICT.value()) {
        throw new IllegalStateException(
            "Ya existe una cuenta registrada con este correo electrónico. Intentá iniciar sesión o contactate con la organización.",
            e);
      }
      throw new IllegalStateException(
          "No pudimos crear tu usuario en este momento. Por favor, intentá nuevamente en unos minutos.",
          e);
    } catch (Exception e) {
      log.error("Error creando usuario para activación | mensaje={}", e.getMessage(), e);
      throw new IllegalStateException(
          "No pudimos crear tu usuario en este momento. Por favor, intentá nuevamente en unos minutos.",
          e);
    }
  }

  private void actualizarPersonaHumana(Long id, PersonaHumanaUpdateRequest request, String token) {
    try {
      this.webClient.put()
          .uri(this.donacionesServiceUrl + "/personas-humanas/" + id)
          .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
          .bodyValue(request)
          .retrieve()
          .toBodilessEntity()
          .block();
    } catch (WebClientResponseException e) {
      log.error("Error actualizando donante en activación | donanteId={} tipo=HUMANA status={} mensaje={}",
          id, e.getStatusCode().value(), e.getMessage(), e);
      throw new IllegalStateException(extraerMensajeAmigable(
          e,
          "No pudimos guardar tus datos. Revisá la información ingresada (como dirección o medios de contacto) e intentá nuevamente."
      ), e);
    } catch (Exception e) {
      log.error("Error actualizando donante en activación | donanteId={} tipo=HUMANA mensaje={}", id, e.getMessage(), e);
      throw new IllegalStateException(
          "No pudimos guardar tus datos en este momento. Por favor, intentá nuevamente en unos minutos.",
          e);
    }
  }

  private void actualizarPersonaJuridica(Long id, PersonaJuridicaUpdateRequest request, String token) {
    try {
      this.webClient.put()
          .uri(this.donacionesServiceUrl + "/personas-juridicas/" + id)
          .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
          .bodyValue(request)
          .retrieve()
          .toBodilessEntity()
          .block();
    } catch (WebClientResponseException e) {
      log.error("Error actualizando donante en activación | donanteId={} tipo=JURIDICA status={} mensaje={}",
          id, e.getStatusCode().value(), e.getMessage(), e);
      throw new IllegalStateException(extraerMensajeAmigable(
          e,
          "No pudimos guardar los datos de la organización. Revisá la información ingresada e intentá nuevamente."
      ), e);
    } catch (Exception e) {
      log.error("Error actualizando donante en activación | donanteId={} tipo=JURIDICA mensaje={}", id, e.getMessage(), e);
      throw new IllegalStateException(
          "No pudimos guardar los datos de la organización en este momento. Por favor, intentá nuevamente en unos minutos.",
          e);
    }
  }

  private void vincularPersonaHumana(Long id, VinculoUsuarioRequest request, String token) {
    try {
      this.webClient.patch()
          .uri(this.donacionesServiceUrl + "/personas-humanas/" + id)
          .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
          .bodyValue(request)
          .retrieve()
          .toBodilessEntity()
          .block();
    } catch (Exception e) {
      log.error("Error vinculando usuario en activación | donanteId={} tipo=HUMANA mensaje={}", id, e.getMessage(), e);
      throw new IllegalStateException(
          "No pudimos finalizar la activación de tu cuenta. Por favor, contactate con la organización para recibir asistencia.",
          e);
    }
  }

  private void vincularPersonaJuridica(Long id, VinculoUsuarioRequest request, String token) {
    try {
      this.webClient.patch()
          .uri(this.donacionesServiceUrl + "/personas-juridicas/" + id)
          .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
          .bodyValue(request)
          .retrieve()
          .toBodilessEntity()
          .block();
    } catch (Exception e) {
      log.error("Error vinculando usuario en activación | donanteId={} tipo=JURIDICA mensaje={}", id, e.getMessage(), e);
      throw new IllegalStateException(
          "No pudimos finalizar la activación de tu cuenta. Por favor, contactate con la organización para recibir asistencia.",
          e);
    }
  }

  private String extraerMensajeAmigable(WebClientResponseException e, String mensajePorDefecto) {
    if (e.getStatusCode().is4xxClientError()) {
      try {
        ErrorResponse err = e.getResponseBodyAs(ErrorResponse.class);
        if (err != null && err.message() != null && !err.message().isBlank()) {
          return err.message();
        }
      } catch (Exception ex) {
        log.trace("No se pudo deserializar ErrorResponse en activación | mensaje={}", ex.getMessage());
      }
      return mensajePorDefecto;
    }
    return "En este momento no pudimos completar la activación de tu cuenta. Por favor, intentá nuevamente en unos minutos.";
  }

  private String generarSystemToken() {
    return Jwts.builder()
        .setSubject("frontend-service")
        .claim("userId", 0L)
        .claim("rol", "ADMIN")
        .claim("permisos", List.of("GESTIONAR_DONANTES", "GESTIONAR_USUARIOS", "EDITAR_PERFIL"))
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + 60000))
        .signWith(Keys.hmacShaKeyFor(this.jwtSecret.getBytes(StandardCharsets.UTF_8)))
        .compact();
  }
}
