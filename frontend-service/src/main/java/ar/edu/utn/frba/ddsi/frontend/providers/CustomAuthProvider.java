package ar.edu.utn.frba.ddsi.frontend.providers;

import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.auth.AuthResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.auth.LoginRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.PermisoDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.RolDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.services.AuthService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.MedioContactoHumanoDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.PersonaJuridicaService;
import ar.edu.utn.frba.ddsi.frontend.dto.UsuarioSesionDTO;
import ar.edu.utn.frba.ddsi.frontend.utils.JwtClaimsReaderUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomAuthProvider implements AuthenticationProvider {
  private final AuthService externalAuthService;
  private final JwtClaimsReaderUtil jwtClaimsReader;
  private final PersonaHumanaService personaHumanaService;
  private final PersonaJuridicaService personaJuridicaService;
  private final EntidadBeneficiariaService entidadBeneficiariaService;

  @Override
  public Authentication authenticate(Authentication authentication) throws AuthenticationException {
    String username = authentication.getName();
    String password = Objects.requireNonNull(authentication.getCredentials()).toString();

    try {
      AuthResponse authResponse = externalAuthService.login(new LoginRequest(username, password));

      if (authResponse == null) throw new BadCredentialsException("Usuario o contraseña inválidos");

      log.debug("Configurando variables de sesión tras autenticación | username={}", username);
      ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
      HttpServletRequest request = attributes.getRequest();

      request.getSession().setAttribute("accessToken", authResponse.accessToken());
      request.getSession().setAttribute("refreshToken", authResponse.refreshToken());
      request.getSession().setAttribute("username", username);

      log.debug("Extrayendo claims del token de acceso | username={}", username);
      Claims claims = jwtClaimsReader.readClaims(authResponse.accessToken());

      Long usuarioId = claims.get(JwtClaimsReaderUtil.CLAIM_USER_ID, Long.class);
      RolDTO rol = RolDTO.valueOf(claims.get(JwtClaimsReaderUtil.CLAIM_ROL, String.class));
      List<PermisoDTO> permisos = ((List<?>) claims.get(JwtClaimsReaderUtil.CLAIM_PERMISOS, List.class)).stream()
        .map(String::valueOf)
        .map(PermisoDTO::valueOf)
        .toList();

      request.getSession().setAttribute("userId", usuarioId);
      request.getSession().setAttribute("rol", rol);
      request.getSession().setAttribute("permisos", permisos);

      UsuarioSesionDTO usuarioDTO = resolverUsuarioSesion(usuarioId, username, rol);
      request.getSession().setAttribute("usuario", usuarioDTO);
      if (usuarioDTO.donanteId() != null) {
        request.getSession().setAttribute("donanteId", usuarioDTO.donanteId());
        request.getSession().setAttribute("tipoDonante", usuarioDTO.tipoDonante());
      }

      List<GrantedAuthority> authorities = new ArrayList<>();
      permisos.forEach(permiso -> authorities.add(new SimpleGrantedAuthority(permiso.name())));
      authorities.add(new SimpleGrantedAuthority("ROLE_" + rol.name()));

      log.info("Sesión de usuario iniciada en frontend | usuarioId={} username={} rol={}", usuarioId, username, rol);
      return new UsernamePasswordAuthenticationToken(username, password, authorities);
    } catch (RuntimeException e) {
      log.warn("Autenticación fallida en frontend | username={} mensaje={}", username, e.getMessage());
      throw new BadCredentialsException("Hubo un error en el sistema de autenticación: " + e.getMessage());
    }
  }

  private UsuarioSesionDTO resolverUsuarioSesion(Long usuarioId, String username, RolDTO rol) {
    String nombreCompleto = username;
    String email = null;
    Long donanteId = null;
    String tipoDonante = null;

    try {
      if (rol == RolDTO.DONANTE) {
        try {
          PersonaHumanaResponse humana = personaHumanaService.findByUserId(usuarioId);
          if (humana != null) {
            donanteId = humana.id();
            tipoDonante = "HUMANA";
            String nom = humana.nombre() != null ? humana.nombre().trim() : "";
            String ape = humana.apellido() != null ? humana.apellido().trim() : "";
            String res = (nom + " " + ape).trim();
            if (!res.isEmpty()) {
              nombreCompleto = res;
            }
            if (humana.contactos() != null) {
              email = humana.contactos().stream()
                  .filter(c -> c.tipo() != null && (c.tipo().toUpperCase().contains("MAIL") || c.tipo().toUpperCase().contains("CORREO")))
                  .map(MedioContactoHumanoDTO::valor)
                  .findFirst()
                  .orElse(null);
            }
          }
        } catch (Exception exHumana) {
          log.debug("Donante humano no encontrado al resolver sesión | userId={} mensaje={}", usuarioId, exHumana.getMessage());
          try {
            PersonaJuridicaResponse juridica = personaJuridicaService.findByUserId(usuarioId);
            if (juridica != null) {
              donanteId = juridica.id();
              tipoDonante = "JURIDICA";
              if (juridica.razonSocial() != null && !juridica.razonSocial().isBlank()) {
                nombreCompleto = juridica.razonSocial().trim();
              }
              if (juridica.contactos() != null) {
                email = juridica.contactos().stream()
                    .filter(c -> c.tipo() != null && (c.tipo().toUpperCase().contains("MAIL") || c.tipo().toUpperCase().contains("CORREO")))
                    .map(MedioContactoDTO::valor)
                    .findFirst()
                    .orElse(null);
              }
            }
          } catch (Exception exJuridica) {
            log.debug("Donante jurídico no encontrado al resolver sesión | userId={} mensaje={}", usuarioId, exJuridica.getMessage());
          }
        }
      } else if (rol == RolDTO.ENTIDAD_BENEFICIARIA) {
        try {
          EntidadBeneficiariaResponse entidad = entidadBeneficiariaService.findByUserId(usuarioId);
          if (entidad != null && entidad.razonSocial() != null && !entidad.razonSocial().isBlank()) {
            nombreCompleto = entidad.razonSocial().trim();
          }
        } catch (Exception exEntidad) {
          log.warn("No se pudieron obtener datos de entidad beneficiaria para sesión | userId={} mensaje={}",
              usuarioId, exEntidad.getMessage());
        }
      } else if (rol == RolDTO.ADMIN) {
        nombreCompleto = "admin".equalsIgnoreCase(username) ? "Administrador General" : "Administrador (" + username + ")";
      }
    } catch (Exception e) {
      log.warn("Error resolviendo perfil de usuario en sesión | username={} mensaje={}", username, e.getMessage());
    }

    return UsuarioSesionDTO.builder()
        .id(usuarioId)
        .username(username)
        .nombreCompleto(nombreCompleto)
        .email(email)
        .rol(rol.name())
        .donanteId(donanteId)
        .tipoDonante(tipoDonante)
        .cantidadNotificaciones(0)
        .autenticado(true)
        .build();
  }

  @Override
  public boolean supports(Class<?> authentication) {
    return authentication.equals(UsernamePasswordAuthenticationToken.class);
  }
}
