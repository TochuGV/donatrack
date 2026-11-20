package ar.edu.utn.frba.ddsi.frontend.web.publico.services;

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
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class ActivarCuentaService {

  private final WebClient webClient;
  private final String authServiceUrl;
  private final String donacionesServiceUrl;
  private final String jwtSecret;
  private final DonanteRegistroViewMapper viewMapper;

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
  }

  public UsuarioCreateResponse activarDonanteJuridico(Long id, DonanteRegistroForm form) {
    if (id == null) {
      throw new IllegalArgumentException("El identificador del donante no puede ser nulo.");
    }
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
    } catch (Exception e) {
      log.error("Error validando disponibilidad de usuario en activación | mensaje={}", e.getMessage(), e);
      throw new IllegalStateException("El nombre de usuario o correo ya se encuentra en uso: " + e.getMessage(), e);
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
    } catch (Exception e) {
      log.error("Error creando usuario para activación | mensaje={}", e.getMessage(), e);
      throw new IllegalStateException("No se pudo generar el usuario: " + e.getMessage(), e);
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
    } catch (Exception e) {
      log.error("Error actualizando donante en activación | donanteId={} tipo=HUMANA mensaje={}", id, e.getMessage(), e);
      throw new IllegalStateException("No se pudieron actualizar los datos del donante: " + e.getMessage(), e);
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
    } catch (Exception e) {
      log.error("Error actualizando donante en activación | donanteId={} tipo=JURIDICA mensaje={}", id, e.getMessage(), e);
      throw new IllegalStateException("No se pudieron actualizar los datos de la entidad donante: " + e.getMessage(), e);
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
      throw new IllegalStateException("No se pudo vincular el usuario al donante: " + e.getMessage(), e);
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
      throw new IllegalStateException("No se pudo vincular el usuario a la entidad donante: " + e.getMessage(), e);
    }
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
