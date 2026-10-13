package ar.edu.utn.frba.ddsi.frontend.providers;

import ar.edu.utn.frba.ddsi.frontend.backend.autenticacion.dto.auth.AuthResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.autenticacion.dto.auth.LoginRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.autenticacion.dto.usuario.PermisoDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.autenticacion.dto.usuario.RolDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.autenticacion.services.AuthService;
import ar.edu.utn.frba.ddsi.frontend.utils.JwtClaimsReaderUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

@Component
@RequiredArgsConstructor
public class CustomAuthProvider implements AuthenticationProvider {
  private static final Logger log = LoggerFactory.getLogger(CustomAuthProvider.class);
  private final AuthService externalAuthService;
  private final JwtClaimsReaderUtil jwtClaimsReader;

  @Override
  public Authentication authenticate(Authentication authentication) throws AuthenticationException {
    String username = authentication.getName();
    String password = Objects.requireNonNull(authentication.getCredentials()).toString();

    try {
      AuthResponse authResponse = externalAuthService.login(new LoginRequest(username, password));

      if (authResponse == null) throw new BadCredentialsException("Usuario o contraseña inválidos");

      log.info("Inicio de sesión exitoso! Configurando variables de sesión");
      ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
      HttpServletRequest request = attributes.getRequest();

      request.getSession().setAttribute("accessToken", authResponse.accessToken());
      request.getSession().setAttribute("refreshToken", authResponse.refreshToken());
      request.getSession().setAttribute("username", username);

      log.info("Extrayendo información del Token");
      Claims claims = jwtClaimsReader.readClaims(authResponse.accessToken());

      Long usuarioId = claims.get(JwtClaimsReaderUtil.CLAIM_USER_ID, Long.class);
      RolDTO rol = RolDTO.valueOf(claims.get(JwtClaimsReaderUtil.CLAIM_ROL, String.class));
      List<PermisoDTO> permisos = ((List<?>) claims.get(JwtClaimsReaderUtil.CLAIM_PERMISOS, List.class)).stream()
        .map(String::valueOf)
        .map(PermisoDTO::valueOf)
        .toList();

      log.info("Cargando información del usuario en sesión");
      request.getSession().setAttribute("userId", usuarioId);
      request.getSession().setAttribute("rol", rol);
      request.getSession().setAttribute("permisos", permisos);

      List<GrantedAuthority> authorities = new ArrayList<>();
      permisos.forEach(permiso -> authorities.add(new SimpleGrantedAuthority(permiso.name())));
      authorities.add(new SimpleGrantedAuthority("ROLE_" + rol.name()));

      return new UsernamePasswordAuthenticationToken(username, password, authorities);
    } catch (RuntimeException e) {
      throw new BadCredentialsException("Hubo un error en el sistema de autenticación: " + e.getMessage());
    }
  }

  @Override
  public boolean supports(Class<?> authentication) {
    return authentication.equals(UsernamePasswordAuthenticationToken.class);
  }
}
