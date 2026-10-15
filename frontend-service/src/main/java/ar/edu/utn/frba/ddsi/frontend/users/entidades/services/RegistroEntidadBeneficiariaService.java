package ar.edu.utn.frba.ddsi.frontend.users.entidades.services;

import ar.edu.utn.frba.ddsi.frontend.backend.autenticacion.dto.usuario.RolDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.autenticacion.dto.usuario.UsuarioCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.autenticacion.dto.usuario.UsuarioCreateResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.common.VinculoUsuarioRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.frontend.users.entidades.dto.RegistroEntidadBeneficiariaForm;
import ar.edu.utn.frba.ddsi.frontend.users.entidades.dto.RegistroResultado;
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

  private final WebClient webClient;
  private final String authServiceUrl;
  private final String donacionesServiceUrl;
  private final String jwtSecret;

  public RegistroEntidadBeneficiariaService(
          @Value("${auth.service.url}") String authServiceUrl,
          @Value("${donaciones.service.url}") String donacionesServiceUrl,
          @Value("${jwt.secret}") String jwtSecret) { // Inyectamos el secreto
    this.webClient = WebClient.builder().build();
    this.authServiceUrl = authServiceUrl;
    this.donacionesServiceUrl = donacionesServiceUrl;
    this.jwtSecret = jwtSecret;
  }

  public RegistroResultado registrar(RegistroEntidadBeneficiariaForm form) {
    // Generamos el token de sistema válido por 30 segundos
    String systemToken = generarSystemToken();

    // Validar usuario
    validarDisponibilidadUsuario(form.getNombreUsuario(), systemToken);

    // Crear entidad
    EntidadBeneficiariaResponse entidadResponse = crearEntidad(form, systemToken);
    Long entidadId = entidadResponse.id();

    // Crear Usuario y vincular
    UsuarioCreateResponse usuarioResponse = null;
    try {
      usuarioResponse = crearUsuario(form.getNombreUsuario(), systemToken);
      vincularUsuario(entidadId, usuarioResponse, systemToken);

    } catch (Exception e) {
      log.error("Fallo crítico en la creación/vinculación de usuario. Iniciando Rollback...");
      borrarEntidadInconsistente(entidadId, systemToken);

      // Lanzamos una excepción para que el Controller muestre el error al usuario
      throw new IllegalStateException("Ocurrió un error al generar las credenciales. Por favor, intente nuevamente.");
    }

    return new RegistroResultado(
            entidadResponse,
            usuarioResponse.nombre(),
            usuarioResponse.contrasenia(),
            form.getMedioContactoTipo(),
            form.getMedioContactoValor()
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
    EntidadBeneficiariaCreateRequest request = new EntidadBeneficiariaCreateRequest(
            form.getRazonSocial(),
            new DireccionDTO(form.getCalle(), form.getAltura(), form.getCiudad(), form.getProvincia(), form.getPais()),
            form.getTelefono(),
            List.of(new RepresentanteDTO(form.getRepresentanteNombre(), form.getRepresentanteApellido(),
                    new MedioContactoDTO(form.getMedioContactoTipo(), form.getMedioContactoValor()), null))
    );

    try {
      return this.webClient.post()
              .uri(this.donacionesServiceUrl + "/entidades-beneficiarias")
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
              .bodyValue(request)
              .retrieve()
              .bodyToMono(EntidadBeneficiariaResponse.class)
              .block();
    } catch (Exception e) {
      throw new IllegalStateException("No se pudo registrar la entidad en el sistema principal.");
    }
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
      log.info("Rollback exitoso: Entidad {} eliminada", entidadId);
    } catch (Exception ex) {
      log.error("Fallo crítico en rollback de entidad {}: {}", entidadId, ex.getMessage());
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