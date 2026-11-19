package ar.edu.utn.frba.ddsi.frontend.web.entidades.services;

import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.RolDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.UsuarioCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.UsuarioCreateResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.common.VinculoUsuarioRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.frontend.web.entidades.dto.RegistroEntidadBeneficiariaForm;
import ar.edu.utn.frba.ddsi.frontend.web.entidades.dto.RegistroResultado;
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

@Slf4j
@Service
public class RegistroEntidadBeneficiariaService {

  private static final String PREFIJO_PAIS_AR = "+54";

  private final WebClient webClient;
  private final String authServiceUrl;
  private final String donacionesServiceUrl;
  private final String jwtSecret;

  public RegistroEntidadBeneficiariaService(
          WebClient.Builder webClientBuilder,
          @Value("${auth.service.url}") String authServiceUrl,
          @Value("${donaciones.service.url}") String donacionesServiceUrl,
          @Value("${jwt.secret}") String jwtSecret) { // Inyectamos el secreto
    this.webClient = webClientBuilder.build();
    this.authServiceUrl = authServiceUrl;
    this.donacionesServiceUrl = donacionesServiceUrl;
    this.jwtSecret = jwtSecret;
  }

  public RegistroResultado registrar(RegistroEntidadBeneficiariaForm form) {
    // Generamos el token de sistema válido por 30 segundos
    String systemToken = generarSystemToken();

    // Validar usuario
    validarDisponibilidadUsuario(form.getNombreUsuario(), systemToken);

    // Crear entidad (con +54 normalizado para los campos telefónicos)
    EntidadBeneficiariaResponse entidadResponse = crearEntidad(form, systemToken);
    Long entidadId = entidadResponse.id();

    // Crear Usuario y vincular
    UsuarioCreateResponse usuarioResponse = null;
    try {
      usuarioResponse = crearUsuario(form.getNombreUsuario(), systemToken);
      vincularUsuario(entidadId, usuarioResponse, systemToken);

    } catch (Exception e) {
      log.error("Error crítico creando o vinculando usuario de entidad (iniciando rollback) | entidadId={} mensaje={}",
          entidadId, e.getMessage(), e);
      borrarEntidadInconsistente(entidadId, systemToken);

      // Lanzamos una excepción para que el Controller muestre el error al usuario
      throw new IllegalStateException("Ocurrió un error al generar las credenciales. Por favor, probá de nuevo.");
    }

    String valorContactoRegistrado = "CORREO".equalsIgnoreCase(form.getMedioContactoTipo())
            ? form.getMedioContactoValor().trim()
            : normalizarTelefonoConPrefijo(form.getMedioContactoValor());

    return new RegistroResultado(
            entidadResponse,
            usuarioResponse.nombre(),
            usuarioResponse.contrasenia(),
            form.getMedioContactoTipo(),
            valorContactoRegistrado
    );
  }

  // --- MÉTODOS PRIVADOS ---

  private void validarDisponibilidadUsuario(String identificador, String token) {
    try {
      this.webClient.post()
              .uri(this.authServiceUrl + "/usuarios/validaciones")
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
              .bodyValue(new UsuarioCreateRequest(identificador, RolDTO.ENTIDAD_BENEFICIARIA))
              .retrieve()
              .toBodilessEntity()
              .block();
    } catch (WebClientResponseException e) {
      if (e.getStatusCode() == HttpStatus.CONFLICT) {
        throw new IllegalArgumentException("El usuario / teléfono '" + identificador + "' ya se encuentra registrado.");
      }
      throw new IllegalStateException("Error de comunicación con el servicio de validación.");
    }
  }

  private EntidadBeneficiariaResponse crearEntidad(RegistroEntidadBeneficiariaForm form, String token) {
    String telefonoConPrefijo = normalizarTelefonoConPrefijo(form.getTelefono());
    String valorContacto = "CORREO".equalsIgnoreCase(form.getMedioContactoTipo())
            ? form.getMedioContactoValor().trim()
            : normalizarTelefonoConPrefijo(form.getMedioContactoValor());

    EntidadBeneficiariaCreateRequest request = new EntidadBeneficiariaCreateRequest(
            form.getRazonSocial(),
            new DireccionDTO(form.getCalle(), form.getAltura(), form.getCiudad(), form.getProvincia(), form.getPais()),
            telefonoConPrefijo,
            List.of(new RepresentanteDTO(form.getRepresentanteNombre(), form.getRepresentanteApellido(),
                    new MedioContactoDTO(form.getMedioContactoTipo(), valorContacto), null))
    );

    try {
      return this.webClient.post()
              .uri(this.donacionesServiceUrl + "/entidades-beneficiarias")
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
              .bodyValue(request)
              .retrieve()
              .bodyToMono(EntidadBeneficiariaResponse.class)
              .block();
    } catch (WebClientResponseException e) {
      String detalle = extraerMensajeErrorBackend(e);
      if (e.getStatusCode().is4xxClientError()) {
        throw new IllegalArgumentException(detalle);
      }
      throw new IllegalStateException(detalle);
    } catch (Exception e) {
      throw new IllegalStateException("No se pudo registrar la entidad en el sistema principal.");
    }
  }

  private String normalizarTelefonoConPrefijo(String rawPhone) {
    if (rawPhone == null || rawPhone.isBlank()) {
      return "";
    }
    String soloDigitos = rawPhone.replaceAll("[^0-9]", "");
    if (soloDigitos.startsWith("54") && soloDigitos.length() > 10) {
      soloDigitos = soloDigitos.substring(2);
    }
    if (soloDigitos.startsWith("0")) {
      soloDigitos = soloDigitos.substring(1);
    }
    return PREFIJO_PAIS_AR + soloDigitos;
  }

  private String extraerMensajeErrorBackend(WebClientResponseException e) {
    try {
      ErrorResponse err = e.getResponseBodyAs(ErrorResponse.class);
      if (err != null) {
        if (err.details() != null && !err.details().isEmpty()) {
          return err.details().values().stream()
                  .flatMap(List::stream)
                  .findFirst()
                  .orElse(err.message() != null ? err.message() : "Los datos ingresados contienen errores de validación.");
        }
        if (err.message() != null && !err.message().isBlank()) {
          return err.message();
        }
      }
    } catch (Exception ex) {
      log.debug("No se pudo deserializar ErrorResponse del backend | mensaje={}", ex.getMessage());
    }
    return "No se pudo registrar la entidad en el sistema principal.";
  }

  private UsuarioCreateResponse crearUsuario(String nombreUsuario, String token) {
    return this.webClient.post()
            .uri(this.authServiceUrl + "/usuarios")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
            .bodyValue(new UsuarioCreateRequest(nombreUsuario, RolDTO.ENTIDAD_BENEFICIARIA))
            .retrieve()
            .bodyToMono(UsuarioCreateResponse.class)
            .block();
  }

  private void vincularUsuario(Long entidadId, UsuarioCreateResponse usuario, String token) {
    this.webClient.patch()
            .uri(this.donacionesServiceUrl + "/entidades-beneficiarias/" + entidadId)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
            .bodyValue(new VinculoUsuarioRequest(usuario.id(), usuario.nombre(), usuario.contrasenia()))
            .retrieve()
            .toBodilessEntity()
            .block();
  }

  private void borrarEntidadInconsistente(Long entidadId, String token) {
    try {
      this.webClient.delete()
              .uri(this.donacionesServiceUrl + "/entidades-beneficiarias/" + entidadId)
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
              .retrieve()
              .toBodilessEntity()
              .block();
      log.info("Rollback de entidad completado | entidadId={}", entidadId);
    } catch (Exception ex) {
      log.error("Error crítico en rollback de entidad | entidadId={} mensaje={}", entidadId, ex.getMessage(), ex);
    }
  }

  private String generarSystemToken() {
    return Jwts.builder()
            .setSubject("frontend-service")
            .claim("userId", 0L)
            .claim("rol", "ADMIN")
            .claim("permisos", List.of("GESTIONAR_ENTIDADES", "GESTIONAR_USUARIOS"))
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + 30000))
            .signWith(Keys.hmacShaKeyFor(this.jwtSecret.getBytes(StandardCharsets.UTF_8)))
            .compact();
  }
}
